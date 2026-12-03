package com.example.aicodereview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ReviewRequest {

    @NotBlank(message = "Language is required")
    private String language;
    @NotBlank(message = "Code is required")
    @Size(max = 50000, message = "Code cannot exceed 50,000 characters")
    private String code;

    public String getLanguage(){
        return language;
    }

    public void setLanguage(String language){
        this.language = language;
    }

    public String getCode(){
        return code;
    }

    public void setCode(String code){
        this.code = code;
    }

}
