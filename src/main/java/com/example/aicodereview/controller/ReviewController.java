package com.example.aicodereview.controller;

import java.util.List;

import com.example.aicodereview.dto.ReviewRequest;
import com.example.aicodereview.dto.ReviewResponse;
import com.example.aicodereview.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService){
        this.reviewService = reviewService;
    }

    @PostMapping
    public ReviewResponse createReview(@Valid @RequestBody ReviewRequest request){
        return reviewService.processReview(request);
    }

    @GetMapping("/{reviewId}")
    public ReviewResponse getReviewByID(@PathVariable String reviewId){
        return reviewService.getReviewById(reviewId);
    }

    @GetMapping
    public List<ReviewResponse> getAllReviews(){
        return reviewService.getAllReviews();
    }
}
