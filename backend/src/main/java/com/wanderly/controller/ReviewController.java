package com.wanderly.controller;

import com.wanderly.dto.ReviewRequest;
import com.wanderly.dto.ReviewResponse;
import com.wanderly.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for submitting and reading traveler reviews on tour packages.
 */
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /** Submits a new traveler rating and comment for a tour package. */
    @PostMapping
    public ResponseEntity<ReviewResponse> submitReview(@Valid @RequestBody ReviewRequest request) {
        ReviewResponse created = reviewService.addReview(request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /** Lists reviews for a specific package ID, or all reviews when omitted. */
    @GetMapping
    public ResponseEntity<List<ReviewResponse>> getReviews(@RequestParam(required = false) Long packageId) {
        if (packageId != null) {
            return ResponseEntity.ok(reviewService.getReviewsForPackage(packageId));
        }
        return ResponseEntity.ok(reviewService.getAllReviews());
    }
}
