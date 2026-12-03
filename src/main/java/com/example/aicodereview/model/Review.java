package com.example.aicodereview.model;

import jakarta.persistence.*;

@Entity
@Table(name="code_reviews")
public class Review {

    @Id
    @Column(name="review_id")
    private String reviewId;

    @Column(nullable = false)
    private String language;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String code;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false, columnDefinition = "TEST")
    private String summary;

    public Review(){
    }

    public Review(String reviewId, String language, String code, String status, String summary){
        this.reviewId = reviewId;
        this.language = language;
        this.code = code;
        this.status = status;
        this.summary = summary;
    }

    public String getReviewId() {
        return reviewId;
    }

    public String getLanguage() {
        return language;
    }

    public String getCode() {
        return code;
    }

    public String getStatus() {
        return status;
    }

    public String getSummary() {
        return summary;
    }
}
