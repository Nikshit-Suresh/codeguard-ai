package com.example.aicodereview.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReviewResponse {

    private String reviewId;
    private String language;
    private String status;
    private String summary;
    private final List<AiReviewResult.Finding> findings;

    public ReviewResponse(String reviewID, String language, String status, String summary) {
        this(reviewID, language, status, summary, null);
    }

    private ReviewResponse(String reviewID, String language, String status, String summary, List<AiReviewResult.Finding> findings) {
        this.reviewId = reviewID;
        this.language = language;
        this.status = status;
        this.summary = summary;
        this.findings = findings;
    }

    public static ReviewResponse structured(String reviewId, String language, String status, AiReviewResult result) {
        return new ReviewResponse(reviewId, language, status, null, List.copyOf(result.findings()));
    }

    public String getReviewId() {
        return reviewId;
    }

    public String getLanguage() {
        return language;
    }

    public String getStatus() {
        return status;
    }

    public String getSummary() {
        return summary;
    }

    public List<AiReviewResult.Finding>getFindings(){
        return findings;
    }

    public Integer getTotalFindings(){
        return findings == null ? null : findings.size();
    }

    public SeveritySummary getSeveritySummary(){
        if(findings == null){
            return null;
        }

        int high=0,medium=0,low=0,info=0;

        for(AiReviewResult.Finding finding : findings){
            if(finding.severity() == null){
                continue;
            }

            switch(finding.severity()){
                case HIGH -> high++;
                case MEDIUM -> medium++;
                case LOW -> low++;
                case INFO -> info++;
            }
        }

        return new SeveritySummary(high,medium,low,info);
    }
}