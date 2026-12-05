package com.example.aicodereview.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.List;

public record AiReviewResult (List<Finding> findings) {
    public record Finding(
            String title,
            Severity severity,
            String evidence,
            String explanation,
            @JsonAlias("fallingScenario")
            String failingScenario,
            String recommendation
    ) {}

    public boolean hasCompleteFindings(){
        return findings!= null && findings.stream().allMatch(
                finding -> finding!=null
                && hasText(finding.title())
                && finding.severity()!=null
                && hasText(finding.evidence())
                && hasText(finding.explanation())
                && hasText(finding.failingScenario())
                && hasText(finding.recommendation())
        );
    }

    private static boolean hasText(String value){
        return value != null && !value.isBlank();
    }

    public enum Severity{
        HIGH,
        MEDIUM,
        LOW,
        INFO
    }
}
