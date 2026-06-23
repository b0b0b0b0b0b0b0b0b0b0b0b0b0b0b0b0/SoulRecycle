package bm.b0b0b0.SoulRecycle.config.settings;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Только то, что {@link bm.b0b0b0.SoulRecycle.service.VanillaRecipeResolver} не умеет:
 * кузнечные апгрейды (netherite) и chainmail (нет рецепта верстака).
 * Остальное — auto-recipe-fallback и {@code recipes/overrides.yml}.
 */
final class RecycleRuleDefaults {

    private static final int[] ARMOR_INGOTS = {5, 8, 7, 4};

    private RecycleRuleDefaults() {
    }

    static Map<String, RecycleRuleSettings> create() {
        Map<String, RecycleRuleSettings> recipes = new LinkedHashMap<>();
        chainmail(recipes);
        netheriteTools(recipes);
        netheriteArmor(recipes);
        return recipes;
    }

    private static void chainmail(Map<String, RecycleRuleSettings> recipes) {
        piece(recipes, "chainmail_helmet", "CHAINMAIL_HELMET", "IRON_INGOT", ARMOR_INGOTS[0]);
        piece(recipes, "chainmail_chestplate", "CHAINMAIL_CHESTPLATE", "IRON_INGOT", ARMOR_INGOTS[1]);
        piece(recipes, "chainmail_leggings", "CHAINMAIL_LEGGINGS", "IRON_INGOT", ARMOR_INGOTS[2]);
        piece(recipes, "chainmail_boots", "CHAINMAIL_BOOTS", "IRON_INGOT", ARMOR_INGOTS[3]);
    }

    private static void netheriteTools(Map<String, RecycleRuleSettings> recipes) {
        netheriteTool(recipes, "netherite_sword", "NETHERITE_SWORD", 2);
        netheriteTool(recipes, "netherite_pickaxe", "NETHERITE_PICKAXE", 3);
        netheriteTool(recipes, "netherite_axe", "NETHERITE_AXE", 3);
        netheriteTool(recipes, "netherite_shovel", "NETHERITE_SHOVEL", 1);
        netheriteTool(recipes, "netherite_hoe", "NETHERITE_HOE", 2);
    }

    private static void netheriteArmor(Map<String, RecycleRuleSettings> recipes) {
        smithingUpgrade(recipes, "netherite_helmet", "NETHERITE_HELMET", ARMOR_INGOTS[0]);
        smithingUpgrade(recipes, "netherite_chestplate", "NETHERITE_CHESTPLATE", ARMOR_INGOTS[1]);
        smithingUpgrade(recipes, "netherite_leggings", "NETHERITE_LEGGINGS", ARMOR_INGOTS[2]);
        smithingUpgrade(recipes, "netherite_boots", "NETHERITE_BOOTS", ARMOR_INGOTS[3]);
    }

    private static void smithingUpgrade(
            Map<String, RecycleRuleSettings> recipes,
            String id,
            String material,
            int diamondAmount
    ) {
        put(recipes, id, material, out("NETHERITE_INGOT", 1), out("DIAMOND", diamondAmount));
    }

    private static void netheriteTool(Map<String, RecycleRuleSettings> recipes, String id, String material, int diamondCount) {
        put(recipes, id, material, out("NETHERITE_INGOT", 1), out("DIAMOND", diamondCount), out("STICK", 2));
    }

    private static void piece(Map<String, RecycleRuleSettings> recipes, String id, String material, String ingot, int count) {
        put(recipes, id, material, out(ingot, count));
    }

    private static void put(
            Map<String, RecycleRuleSettings> recipes,
            String id,
            String material,
            RecycleRuleSettings.RecycleOutputSettings... outputs
    ) {
        RecycleRuleSettings rule = new RecycleRuleSettings();
        rule.match.material = material;
        List<RecycleRuleSettings.RecycleOutputSettings> list = new ArrayList<>(outputs.length);
        for (RecycleRuleSettings.RecycleOutputSettings output : outputs) {
            list.add(output);
        }
        rule.outputs = list;
        recipes.put(id, rule);
    }

    private static RecycleRuleSettings.RecycleOutputSettings out(String material, int amount) {
        RecycleRuleSettings.RecycleOutputSettings output = new RecycleRuleSettings.RecycleOutputSettings();
        output.material = material;
        output.amount = amount;
        return output;
    }
}
