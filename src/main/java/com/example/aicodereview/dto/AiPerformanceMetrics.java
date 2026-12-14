package com.example.aicodereview.dto;

public record AiPerformanceMetrics(
        Double totalDurationSeconds,
        Double loadDurationSeconds,
        Double promptEvalDurationSeconds,
        Double evalDurationSeconds,
        Integer promptEvalCount,
        Integer promptEvalCachedCount,
        Integer evalCount,
        Double tokensPerSecond,
        Boolean done,
        String doneReason
) {
}
