package bm.b0b0b0.SoulRecycle.service;

import bm.b0b0b0.SoulRecycle.config.PluginConfig;
import bm.b0b0b0.SoulRecycle.model.RecycleDamagedPolicy;
import bm.b0b0b0.SoulRecycle.model.RecycleEnchantedPolicy;
import bm.b0b0b0.SoulRecycle.model.RecycleMatch;
import bm.b0b0b0.SoulRecycle.model.RecycleNamedPolicy;
import bm.b0b0b0.SoulRecycle.model.RecycleOutput;
import bm.b0b0b0.SoulRecycle.model.RecycleRule;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;

public final class VanillaRecipeResolver {

    private final EnumMap<Material, RecycleRule> cache = new EnumMap<>(Material.class);

    public void clearCache() {
        cache.clear();
    }

    public RecycleRule resolve(Material material, PluginConfig config) {
        if (material == null || material.isAir() || !material.isItem()) {
            return null;
        }
        RecycleRule cached = cache.get(material);
        if (cached != null) {
            return cached;
        }
        RecycleRule resolved = buildRule(material, config);
        if (resolved != null) {
            cache.put(material, resolved);
        }
        return resolved;
    }

    private RecycleRule buildRule(Material material, PluginConfig config) {
        List<Recipe> recipes = Bukkit.getRecipesFor(new ItemStack(material));
        Recipe recipe = recipes.isEmpty() ? null : pickProductionRecipe(recipes, material);
        if (recipe != null) {
            return buildCraftingRule(material, recipe, config);
        }
        Recipe fragmentation = findIngotFragmentationRecipe(material);
        if (fragmentation != null) {
            return buildIngotFragmentationRule(material, fragmentation, config);
        }
        return null;
    }

    private RecycleRule buildCraftingRule(Material material, Recipe recipe, PluginConfig config) {
        List<RecycleOutput> outputs = reverseCrafting(recipe);
        if (outputs.isEmpty()) {
            return null;
        }
        int craftYield = Math.max(1, recipe.getResult().getAmount());
        return createRule(material, outputs, craftYield, config);
    }

    /** 1 слиток → 9 самородков: рецепт лежит в getRecipesFor(NUGGET), не INGOT. */
    private RecycleRule buildIngotFragmentationRule(Material ingot, Recipe recipe, PluginConfig config) {
        int nuggetAmount = Math.max(1, recipe.getResult().getAmount());
        List<RecycleOutput> outputs = List.of(new RecycleOutput(recipe.getResult().getType(), nuggetAmount));
        return createRule(ingot, outputs, 1, config);
    }

    private Recipe findIngotFragmentationRecipe(Material ingot) {
        if (!ingot.name().endsWith("_INGOT")) {
            return null;
        }
        Material nugget = nuggetMaterialForIngot(ingot);
        if (nugget == null || nugget.isAir()) {
            return null;
        }
        for (Recipe candidate : Bukkit.getRecipesFor(new ItemStack(nugget))) {
            if (!isCraftingRecipe(candidate) || !isFragmentProductionRecipe(candidate)) {
                continue;
            }
            EnumMap<Material, Integer> ingredients = gatherIngredients(candidate);
            if (ingredients.size() == 1 && ingredients.containsKey(ingot)) {
                return candidate;
            }
        }
        return null;
    }

    private Material nuggetMaterialForIngot(Material ingot) {
        String name = ingot.name();
        if (!name.endsWith("_INGOT")) {
            return null;
        }
        return Material.matchMaterial(name.substring(0, name.length() - "_INGOT".length()) + "_NUGGET");
    }

    private RecycleRule createRule(
            Material material,
            List<RecycleOutput> outputs,
            int craftYield,
            PluginConfig config
    ) {
        RecycleMatch match = new RecycleMatch(
                material,
                null,
                config.defaultEnchantedPolicy(),
                config.defaultNamedPolicy(),
                config.defaultDamagedPolicy()
        );
        return new RecycleRule(
                "vanilla:" + material.name().toLowerCase(),
                match,
                outputs,
                config.defaultRecycleCost(),
                100,
                0,
                true,
                Math.max(1, craftYield)
        );
    }

    /**
     * Берём рецепт «сборки» (слиток → самородки), не «разборки» (блок → 9 пыли)
     * и не «склейки» (9 самородков → слиток).
     */
    private Recipe pickProductionRecipe(List<Recipe> recipes, Material target) {
        Recipe best = null;
        int bestBatch = 0;
        for (Recipe recipe : recipes) {
            if (!isCraftingRecipe(recipe)) {
                continue;
            }
            if (!recipe.getResult().getType().equals(target)) {
                continue;
            }
            if (isStorageDecomposeRecipe(recipe)) {
                continue;
            }
            if (isFragmentProductionRecipe(recipe)) {
                continue;
            }
            if (isFragmentCombineRecipe(recipe, target)) {
                continue;
            }
            int batch = recipe.getResult().getAmount();
            if (batch > bestBatch) {
                best = recipe;
                bestBatch = batch;
            }
        }
        return best;
    }

    /** 1 блок → 9 пыли, 1 бревно → 4 доски. */
    private boolean isStorageDecomposeRecipe(Recipe recipe) {
        int resultAmount = recipe.getResult().getAmount();
        if (resultAmount <= 1) {
            return false;
        }
        EnumMap<Material, Integer> ingredients = gatherIngredients(recipe);
        if (ingredients.size() != 1) {
            return false;
        }
        Material ingredient = ingredients.keySet().iterator().next();
        Material result = recipe.getResult().getType();
        if (ingredient.name().endsWith("_BLOCK") && !result.name().endsWith("_BLOCK")) {
            return true;
        }
        return ingredient.name().endsWith("_LOG") && result.name().endsWith("_PLANKS");
    }

    /** 1 слиток → 9 самородков (разбиваем, не собираем). */
    private boolean isFragmentProductionRecipe(Recipe recipe) {
        int resultAmount = recipe.getResult().getAmount();
        if (resultAmount <= 1) {
            return false;
        }
        EnumMap<Material, Integer> ingredients = gatherIngredients(recipe);
        if (ingredients.size() != 1) {
            return false;
        }
        Material ingredient = ingredients.keySet().iterator().next();
        Material result = recipe.getResult().getType();
        return ingredient.name().endsWith("_INGOT") && result.name().endsWith("_NUGGET");
    }

    /** 9 самородков → 1 слиток и т.п. — не разбор, а повторный крафт. */
    private boolean isFragmentCombineRecipe(Recipe recipe, Material target) {
        if (recipe.getResult().getAmount() != 1) {
            return false;
        }
        EnumMap<Material, Integer> ingredients = gatherIngredients(recipe);
        if (ingredients.size() != 1) {
            return false;
        }
        Material ingredient = ingredients.keySet().iterator().next();
        Material result = recipe.getResult().getType();
        if (!result.equals(target)) {
            return false;
        }
        int total = ingredients.get(ingredient);
        if (total < 2) {
            return false;
        }
        return ingredient.name().endsWith("_NUGGET") && result.name().endsWith("_INGOT");
    }

    private boolean isCraftingRecipe(Recipe recipe) {
        return recipe instanceof ShapedRecipe || recipe instanceof ShapelessRecipe;
    }

    private EnumMap<Material, Integer> gatherIngredients(Recipe recipe) {
        EnumMap<Material, Integer> ingredients = new EnumMap<>(Material.class);
        if (recipe instanceof ShapelessRecipe shapeless) {
            collectChoices(shapeless.getChoiceList(), ingredients);
        } else if (recipe instanceof ShapedRecipe shaped) {
            collectChoices(shaped.getChoiceMap().values(), ingredients);
        }
        return ingredients;
    }

    private List<RecycleOutput> reverseCrafting(Recipe recipe) {
        EnumMap<Material, Integer> ingredients = gatherIngredients(recipe);
        List<RecycleOutput> outputs = new ArrayList<>(ingredients.size());
        for (Map.Entry<Material, Integer> entry : ingredients.entrySet()) {
            if (entry.getValue() <= 0) {
                continue;
            }
            outputs.add(new RecycleOutput(entry.getKey(), entry.getValue()));
        }
        return outputs;
    }

    private void collectChoices(Iterable<RecipeChoice> choices, EnumMap<Material, Integer> ingredients) {
        for (RecipeChoice choice : choices) {
            Material material = resolveChoice(choice);
            if (material == null || material.isAir()) {
                continue;
            }
            ingredients.merge(material, 1, Integer::sum);
        }
    }

    private Material resolveChoice(RecipeChoice choice) {
        if (choice instanceof RecipeChoice.MaterialChoice materialChoice) {
            if (!materialChoice.getChoices().isEmpty()) {
                return materialChoice.getChoices().iterator().next();
            }
            return null;
        }
        if (choice instanceof RecipeChoice.ExactChoice exactChoice) {
            List<ItemStack> items = exactChoice.getChoices();
            if (items.isEmpty()) {
                return null;
            }
            return items.get(0).getType();
        }
        return null;
    }
}
