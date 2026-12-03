package com.example.aicodereview.exception;

public class AiReviewException extends RuntimeException {

    public AiReviewException(String message){
        super(message);
    }

    public AiReviewException(String message, Throwable cause){
        super(message, cause);
    }
}
