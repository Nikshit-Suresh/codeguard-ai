package com.example.aicodereview.service;

import com.example.aicodereview.dto.AiReviewResult;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;

import com.example.aicodereview.dto.ReviewRequest;
import com.example.aicodereview.dto.ReviewResponse;
import com.example.aicodereview.model.Review;
import com.example.aicodereview.repository.ReviewRepository;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final AiReviewProvider aiReviewProvider;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    // Retrieve the review from the database (GET Feature in Postman)
    public ReviewResponse getReviewById(String reviewId) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Review not found"
                ));

        return toReviewResponse(review);
    }

    public List<ReviewResponse> getAllReviews(){
        return reviewRepository.findAll().stream()
                .map(this::toReviewResponse)
                .toList();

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

        return toReviewResponse(review);
    }

    private ReviewResponse toReviewResponse(Review review){
        String summary = review.getSummary();

        if(summary!=null && summary.stripLeading().startsWith("{")){
            try{
                AiReviewResult result = jsonMapper.readValue(summary,AiReviewResult.class);

                if(result!=null && result.hasCompleteFindings()){
                    return ReviewResponse.structured(review.getReviewId(),review.getLanguage(),
                            review.getStatus(), result);
                }
            } catch (JacksonException ex) {
                //Preserve the original summary if structured parsing fails.
            }
        }

        return new ReviewResponse(review.getReviewId(),
                review.getLanguage(),review.getStatus(),
                summary);
    }
}
