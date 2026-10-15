package com.wanderly.service;

import com.wanderly.dto.ReviewRequest;
import com.wanderly.dto.ReviewResponse;
import com.wanderly.exception.ResourceNotFoundException;
import com.wanderly.model.Review;
import com.wanderly.repository.PackageRepository;
import com.wanderly.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final PackageRepository packageRepository;

    public ReviewService(ReviewRepository reviewRepository, PackageRepository packageRepository) {
        this.reviewRepository = reviewRepository;
        this.packageRepository = packageRepository;
    }

    @Transactional
    public ReviewResponse addReview(ReviewRequest req) {
        // Validate package exists
        packageRepository.findById(req.getPackageId())
                .orElseThrow(() -> new ResourceNotFoundException("Package not found with id: " + req.getPackageId()));

        Review r = new Review();
        r.setPackageId(req.getPackageId());
        r.setReviewerName(req.getReviewerName().trim());
        r.setReviewerEmail(req.getReviewerEmail().trim().toLowerCase());
        r.setRating(req.getRating());
        r.setComment(req.getComment().trim());

        Review saved = reviewRepository.insert(r);
        return ReviewResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsForPackage(Long packageId) {
        return reviewRepository.findByPackageId(packageId).stream()
                .map(ReviewResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getAllReviews() {
        return reviewRepository.findAll().stream()
                .map(ReviewResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
