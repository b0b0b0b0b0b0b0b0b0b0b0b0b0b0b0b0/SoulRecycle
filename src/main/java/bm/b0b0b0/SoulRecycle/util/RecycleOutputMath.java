package bm.b0b0b0.SoulRecycle.util;

import bm.b0b0b0.SoulRecycle.model.RecycleOutput;
import java.util.ArrayList;
import java.util.List;

public final class RecycleOutputMath {

    private RecycleOutputMath() {
    }

    public static int craftBatches(int stackSize, int craftYield) {
        if (stackSize <= 0) {
            return 0;
        }
        int yield = Math.max(1, craftYield);
        return stackSize / yield;
    }

    public static int scaledAmount(int perBatchAmount, int stackSize, int craftYield) {
        if (perBatchAmount <= 0 || stackSize <= 0) {
            return 0;
        }
        int yield = Math.max(1, craftYield);
        return (int) Math.floor(perBatchAmount * (double) stackSize / yield);
    }

    public static int expectedScavengeAmount(int perBatchAmount, int batches, int extractChance, boolean guaranteeMinOne) {
        if (perBatchAmount <= 0 || batches <= 0) {
            return 0;
        }
        int expected = (int) Math.floor(batches * (long) perBatchAmount * extractChance / 100.0D);
        if (expected <= 0 && guaranteeMinOne) {
            return perBatchAmount;
        }
        return expected;
    }

    public static List<RecycleOutput> scale(
            List<RecycleOutput> base,
            double ratio,
            int stackSize,
            int craftYield
    ) {
        List<RecycleOutput> result = new ArrayList<>(base.size());
        for (RecycleOutput output : base) {
            int amount = (int) Math.floor(scaledAmount(output.amount(), stackSize, craftYield) * ratio);
            if (amount <= 0) {
                continue;
            }
            result.add(new RecycleOutput(output.material(), amount));
        }
        return result;
    }

    public static List<RecycleOutput> scavengeExpected(
            List<RecycleOutput> base,
            int stackSize,
            int craftYield,
            int eligibleCount,
            int extractChance,
            boolean guaranteeMinOne
    ) {
        int batches = craftBatches(stackSize, craftYield);
        int eligible = Math.min(Math.max(eligibleCount, 0), base.size());
        List<RecycleOutput> result = new ArrayList<>(eligible);
        for (int index = 0; index < eligible; index++) {
            RecycleOutput output = base.get(index);
            int amount = expectedScavengeAmount(output.amount(), batches, extractChance, guaranteeMinOne);
            if (amount <= 0) {
                continue;
            }
            result.add(new RecycleOutput(output.material(), amount));
        }
        return result;
    }

    public static List<RecycleOutput> scavengeMax(
            List<RecycleOutput> base,
            int stackSize,
            int craftYield,
            int eligibleCount
    ) {
        int eligible = Math.min(Math.max(eligibleCount, 0), base.size());
        List<RecycleOutput> result = new ArrayList<>(eligible);
        for (int index = 0; index < eligible; index++) {
            RecycleOutput output = base.get(index);
            int amount = scaledAmount(output.amount(), stackSize, craftYield);
            if (amount <= 0) {
                continue;
            }
            result.add(new RecycleOutput(output.material(), amount));
        }
        return result;
    }
}
