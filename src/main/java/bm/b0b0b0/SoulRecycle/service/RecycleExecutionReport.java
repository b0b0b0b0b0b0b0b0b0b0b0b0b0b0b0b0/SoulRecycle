package bm.b0b0b0.SoulRecycle.service;

public record RecycleExecutionReport(
        RecycleExecutionResult result,
        int inputAmount,
        int processedAmount,
        int brokenAmount,
        double chargedCost
) {
    public static RecycleExecutionReport of(RecycleExecutionResult result, int inputAmount) {
        return new RecycleExecutionReport(result, inputAmount, inputAmount, 0, 0.0D);
    }

    public static RecycleExecutionReport of(
            RecycleExecutionResult result,
            int inputAmount,
            int processedAmount,
            int brokenAmount
    ) {
        return new RecycleExecutionReport(result, inputAmount, processedAmount, brokenAmount, 0.0D);
    }

    public static RecycleExecutionReport of(
            RecycleExecutionResult result,
            int inputAmount,
            int processedAmount,
            int brokenAmount,
            double chargedCost
    ) {
        return new RecycleExecutionReport(result, inputAmount, processedAmount, brokenAmount, chargedCost);
    }
}
