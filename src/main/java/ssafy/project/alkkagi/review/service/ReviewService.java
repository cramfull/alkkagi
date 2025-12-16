package ssafy.project.alkkagi.review.service;

import ssafy.project.alkkagi.review.dto.request.CreateReviewRequestDto;
import ssafy.project.alkkagi.review.dto.request.UpdateReviewRequestDto;

public interface ReviewService {

    void createReview(Long userId, CreateReviewRequestDto dto);

    void updateReview(Long userId, Long reviewId, UpdateReviewRequestDto updateReviewRequestDto);

}
