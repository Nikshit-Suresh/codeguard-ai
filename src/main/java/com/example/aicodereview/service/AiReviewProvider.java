package com.example.aicodereview.service;

public interface AiReviewProvider {

    String analyzeCode(String language, String code);
}
