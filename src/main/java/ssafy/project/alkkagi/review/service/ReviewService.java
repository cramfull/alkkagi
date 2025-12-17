package ssafy.project.alkkagi.review.service;

import ssafy.project.alkkagi.review.dto.request.CreateReviewRequestDto;
import ssafy.project.alkkagi.review.dto.request.UpdateReviewRequestDto;

public interface ReviewService {

    void findReviewsInSubmission(Long submissionId);

    void createReview(Long userId, CreateReviewRequestDto dto);

    void updateReview(Long userId, Long reviewId, UpdateReviewRequestDto updateReviewRequestDto);

    void deleteReview(Long userId, Long reviewId);

    boolean likeReview(Long userId, Long reviewId);

}
