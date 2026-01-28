package com.muruz.calculator.model;

public record CalculationResult(
        int iteration,
        int functionNumber,
        String result,
        long executionTimeMs,
        int bufferedCount
) {
    public static CalculationResult success(int iteration, int functionNumber, double value, long executionTimeMs, int bufferedCount) {
        return new CalculationResult(iteration, functionNumber, String.valueOf(value), executionTimeMs, bufferedCount);
    }

    public static CalculationResult error(int iteration, int functionNumber, String errorMessage) {
        return new CalculationResult(iteration, functionNumber, "error: " + errorMessage, 0, 0);
    }

    public boolean isError() {
        return result.startsWith("error:");
    }
}
