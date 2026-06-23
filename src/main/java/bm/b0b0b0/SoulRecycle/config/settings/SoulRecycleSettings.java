package bm.b0b0b0.SoulRecycle.config.settings;

import java.util.ArrayList;
import java.util.List;
import net.elytrium.serializer.annotations.Comment;
import net.elytrium.serializer.annotations.CommentValue;
import net.elytrium.serializer.annotations.NewLine;
import net.elytrium.serializer.language.object.YamlSerializable;

@Comment(@CommentValue("SoulRecycle — лимиты, policy, economy. Рецепты — Java + recipes/overrides.yml"))
public final class SoulRecycleSettings extends YamlSerializable {

    public SoulRecycleSettings() {
        super(SoulRecycleSerializerConfig.INSTANCE);
    }

    @NewLine
    public GeneralSettings general = new GeneralSettings();

    @NewLine
    public LimitsSettings limits = new LimitsSettings();

    @NewLine
    public EconomySettings economy = new EconomySettings();

    @NewLine
    public PolicySettings policy = new PolicySettings();

    @NewLine
    public ScavengeSettings scavenge = new ScavengeSettings();

    @NewLine
    public WorldsSettings worlds = new WorldsSettings();

    @NewLine
    public LoggingSettings logging = new LoggingSettings();

    public static final class GeneralSettings {
        public String locale = "ru";
        public boolean debug = false;

        @Comment(@CommentValue("Если нет ручного правила — разбор по ванильному рецепту крафта"))
        public boolean autoRecipeFallback = true;

        @Comment(@CommentValue("Комиссия для auto-recipe правил"))
        public double defaultRecycleCost = 5.0D;
    }

    public static final class LimitsSettings {
        public long cooldownMs = 500L;
        public int maxRecyclesPerMinute = 30;
    }

    public static final class EconomySettings {
        @Comment(@CommentValue("Бесплатная переработка только с soulrecycle.bypass (OP сам по себе не отключает оплату)"))
        public boolean vaultEnabled = true;
        public String insufficientFundsKey = "recycle-no-money";
        public String currencyLabel = "₽";

        @Comment(@CommentValue("Проверяемые скидки soulrecycle.discount.<N>, сверху вниз"))
        public List<Integer> discountTiers = defaultDiscountTiers();
    }

    private static List<Integer> defaultDiscountTiers() {
        List<Integer> tiers = new ArrayList<>();
        tiers.add(100);
        tiers.add(75);
        tiers.add(50);
        tiers.add(25);
        tiers.add(20);
        tiers.add(15);
        tiers.add(10);
        tiers.add(5);
        return tiers;
    }

    @Comment(@CommentValue("Scavenge — шансы поломки, извлечения ресурсов и снятия чар в книги."))
    public static final class ScavengeSettings {
        @Comment(@CommentValue("false = только детерминированная переработка (policy.damaged scale-output)"))
        public boolean enabled = true;

        @NewLine
        public ScavengeBreakSettings breakChance = new ScavengeBreakSettings();

        @NewLine
        public ScavengeMaterialSettings materials = new ScavengeMaterialSettings();

        @NewLine
        public ScavengeEnchantSettings enchants = new ScavengeEnchantSettings();
    }

    public static final class ScavengeBreakSettings {
        @Comment(@CommentValue("Базовый шанс % что предмет сломается — ничего не вернётся"))
        public int baseChance = 8;
        @Comment(@CommentValue("Доп. % за каждое зачарование на предмете"))
        public int perEnchant = 2;
        @Comment(@CommentValue("Потолок суммарного шанса поломки"))
        public int maxChance = 50;
        @Comment(@CommentValue("Доп. % при нулевой прочности (линейно от 100% до 0%)"))
        public int durabilityExtraMax = 50;
    }

    public static final class ScavengeMaterialSettings {
        @Comment(@CommentValue("false = ресурсы выдаются как раньше (scale-output / полный выход)"))
        public boolean enabled = true;
        @Comment(@CommentValue("Шанс % вернуть каждый подходящий ингредиент"))
        public int extractChance = 75;
        @Comment(@CommentValue("При износе часть ингредиентов не участвует (floor(%прочности × кол-во))"))
        public boolean durabilityLimitsSlots = true;
        @Comment(@CommentValue("Если все роллы провалились — всё равно вернуть 1 случайный eligible ингредиент"))
        public boolean guaranteeMinOne = true;
    }

    public static final class ScavengeEnchantSettings {
        @Comment(@CommentValue("Снятие чар в книги — только при policy.enchanted: strip"))
        public boolean enabled = true;
        @Comment(@CommentValue("Базовый шанс % провала извлечения чара"))
        public int baseFailChance = 10;
        @Comment(@CommentValue("Доп. % провала на макс. уровне чара (× текущий/макс)"))
        public int levelFailScale = 10;

        @NewLine
        public ScavengeDegradeSettings degrade = new ScavengeDegradeSettings();
    }

    public static final class ScavengeDegradeSettings {
        @Comment(@CommentValue("При провале — второй шанс: книга на уровень ниже"))
        public boolean enabled = true;
        @Comment(@CommentValue("Базовый шанс % что даже пониженный уровень не вернётся"))
        public int baseFailChance = 50;
        @Comment(@CommentValue("Доп. % провала понижения на макс. уровне чара"))
        public int levelFailScale = 5;
    }

    public static final class PolicySettings {
        @Comment(@CommentValue("deny | allow | strip — strip нужен для scavenge.enchants (книги)"))
        public String enchanted = "strip";
        @Comment(@CommentValue("deny | allow"))
        public String named = "deny";
        @Comment(@CommentValue("deny — отказ если предмет хоть чуть-чуть повреждён (damage>0)"))
        @Comment(@CommentValue("scale-output — каждый ресурс × % оставшейся прочности (округление вниз)"))
        @Comment(@CommentValue("allow — прочность не проверяется, полный выход"))
        public String damaged = "scale-output";
    }

    public static final class WorldsSettings {
        public List<String> blacklist = new ArrayList<>();
    }

    public static final class LoggingSettings {
        public boolean enabled = false;
        public boolean file = true;
    }
}
