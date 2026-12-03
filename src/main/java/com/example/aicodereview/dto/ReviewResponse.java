package com.example.aicodereview.dto;

public class ReviewResponse {

    private String language;
    private String status;
    private String summary;
    private String reviewId;

    public ReviewResponse(String reviewID, String language, String status, String summary){
        this.language = language;
        this.status = status;
        this.summary = summary;
        this.reviewId = reviewID;
    }

    public String getLanguage(){
        return language;
    }

    public String getStatus(){
        return status;
    }

    public String getSummary(){
        return summary;
    }

    public String getReviewId(){ return reviewId;}
}