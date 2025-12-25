package ssafy.project.alkkagi.review.service;

import jakarta.servlet.http.HttpServletRequest;
import ssafy.project.alkkagi.commons.dto.PageRequestDto;
import ssafy.project.alkkagi.commons.dto.PageResponseDto;
import ssafy.project.alkkagi.review.dto.request.CreateReviewRequestDto;
import ssafy.project.alkkagi.review.dto.request.UpdateReviewRequestDto;
import ssafy.project.alkkagi.review.dto.response.LikeReviewResponseDto;
import ssafy.project.alkkagi.review.dto.response.MyReviewResponseDto;
import ssafy.project.alkkagi.review.dto.response.RequireReviewResponseDto;
import ssafy.project.alkkagi.review.dto.response.ReviewMatchResponseDto;
import ssafy.project.alkkagi.review.dto.response.ReviewResponseDto;
import ssafy.project.alkkagi.review.entity.Review;

import java.util.List;

public interface ReviewService {

    List<ReviewResponseDto> findReviewsInSubmission(Long submissionId, Long userId);

    Review createReview(Long userId, CreateReviewRequestDto dto, HttpServletRequest request);

    void createReviewByBot(Long userId, CreateReviewRequestDto dto);

    void updateReview(Long userId, Long reviewId, UpdateReviewRequestDto updateReviewRequestDto, HttpServletRequest request);

    void deleteReview(Long userId, Long reviewId, HttpServletRequest request);

    LikeReviewResponseDto likeReview(Long userId, Long reviewId);

    ReviewMatchResponseDto getReviewMatches(Long userid, Long campaignProblemId);

    PageResponseDto<RequireReviewResponseDto> getRequireReviews(Long userId, PageRequestDto pageRequestDto);

    PageResponseDto<MyReviewResponseDto> getMyReceiveReviews(Long userid, PageRequestDto pageRequestDto);

    PageResponseDto<MyReviewResponseDto> getMyWrittenReviews(Long userId, PageRequestDto pageRequestDto);
}
