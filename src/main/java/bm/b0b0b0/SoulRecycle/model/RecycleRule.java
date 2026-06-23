package bm.b0b0b0.SoulRecycle.model;

import java.util.List;

public record RecycleRule(
        String id,
        RecycleMatch match,
        List<RecycleOutput> outputs,
        double cost,
        int successChance,
        int experience,
        boolean returnOnFail,
        int craftYield
) {
    public RecycleRule {
        outputs = List.copyOf(outputs);
        if (craftYield < 1) {
            craftYield = 1;
        }
    }

    public RecycleRule(
            String id,
            RecycleMatch match,
            List<RecycleOutput> outputs,
            double cost,
            int successChance,
            int experience,
            boolean returnOnFail
    ) {
        this(id, match, outputs, cost, successChance, experience, returnOnFail, 1);
    }
}
