package bm.b0b0b0.SoulRecycle.config.settings;

import java.util.ArrayList;
import java.util.List;

public final class RecycleRuleSettings {

    public RecycleMatchSettings match = new RecycleMatchSettings();
    public List<RecycleOutputSettings> outputs = new ArrayList<>();
    public double cost = 5.0D;
    public int successChance = 100;
    public int experience = 0;
    public boolean returnOnFail = true;
    public int craftYield = 1;

    public static final class RecycleMatchSettings {
        public String material = "STONE";
        public Double minDurabilityPercent = null;
        public String enchanted = null;
        public String named = null;
        public String damaged = null;
    }

    public static final class RecycleOutputSettings {
        public String material = "AIR";
        public int amount = 1;
    }
}
