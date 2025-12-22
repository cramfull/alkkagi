package ssafy.project.alkkagi.review.service;

import ssafy.project.alkkagi.review.dto.request.CreateReviewRequestDto;
import ssafy.project.alkkagi.review.dto.request.UpdateReviewRequestDto;
import ssafy.project.alkkagi.review.dto.response.ReviewMatchResponseDto;
import ssafy.project.alkkagi.review.dto.response.ReviewResponseDto;
import ssafy.project.alkkagi.review.entity.Review;

import java.util.List;

public interface ReviewService {

    List<ReviewResponseDto> findReviewsInSubmission(Long submissionId, Long userId);

    void createReview(Long userId, CreateReviewRequestDto dto);

    void updateReview(Long userId, Long reviewId, UpdateReviewRequestDto updateReviewRequestDto);

    void deleteReview(Long userId, Long reviewId);

    boolean likeReview(Long userId, Long reviewId);

    ReviewMatchResponseDto getReviewMatches(Long userid, Long campaignProblemId);
}
