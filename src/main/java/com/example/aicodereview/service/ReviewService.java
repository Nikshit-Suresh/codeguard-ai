package com.example.aicodereview.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.aicodereview.dto.ReviewRequest;
import com.example.aicodereview.dto.ReviewResponse;
import com.example.aicodereview.model.Review;
import com.example.aicodereview.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final AiReviewProvider aiReviewProvider;

    // Retrieve the review from the database (GET Feature in Postman)
    public ReviewResponse getReviewById(String reviewId) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Review not found"
                ));

        return new ReviewResponse(
                review.getReviewId(),
                review.getLanguage(),
                review.getStatus(),
                review.getSummary()
        );
    }

    public List<ReviewResponse> getAllReviews(){
        return reviewRepository.findAll().stream()
                .map(review -> new ReviewResponse(
                        review.getReviewId(),
                        review.getLanguage(),
                        review.getStatus(),
                        review.getSummary())).toList();
    }

    public ReviewService(ReviewRepository reviewRepository,
                         AiReviewProvider aiReviewProvider){
        this.reviewRepository = reviewRepository;
        this.aiReviewProvider = aiReviewProvider;
    }


    // Display in postman and update the review into the database (POST Feature in Postman)
    public ReviewResponse processReview(ReviewRequest request){

        String reviewID = UUID.randomUUID().toString();

        String summary = aiReviewProvider.analyzeCode(request.getLanguage(),
                request.getCode());

        Review review = new Review(reviewID,
                request.getLanguage(),
                request.getCode(),
                "SUCCESS",
                summary);

        reviewRepository.save(review);

        return new ReviewResponse(reviewID, request.getLanguage(),"SUCCESS", summary);
    }
}
