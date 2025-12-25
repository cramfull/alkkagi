package ssafy.project.alkkagi.review.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ssafy.project.alkkagi.commons.dto.PageRequestDto;
import ssafy.project.alkkagi.commons.dto.PageResponseDto;
import ssafy.project.alkkagi.commons.dto.SuccessResponse;
import ssafy.project.alkkagi.review.dto.request.CreateReviewRequestDto;
import ssafy.project.alkkagi.review.dto.request.UpdateReviewRequestDto;
import ssafy.project.alkkagi.review.dto.response.LikeReviewResponseDto;
import ssafy.project.alkkagi.review.dto.response.MyReviewResponseDto;
import ssafy.project.alkkagi.review.dto.response.RequireReviewResponseDto;
import ssafy.project.alkkagi.review.dto.response.ReviewMatchResponseDto;
import ssafy.project.alkkagi.review.dto.response.ReviewResponseDto;
import ssafy.project.alkkagi.review.entity.Review;
import ssafy.project.alkkagi.review.service.ReviewService;
import ssafy.project.alkkagi.user.service.security.CustomUserDetails;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/{submissionId}")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse detailReviewInSubmission(
        @AuthenticationPrincipal CustomUserDetails customUserDetails,
        @PathVariable("submissionId") Long submissionId
    ) {
        Long userId = customUserDetails.getUserId();
        List<ReviewResponseDto> reviewList = reviewService.findReviewsInSubmission(submissionId, userId);
        return SuccessResponse.success("리뷰 작성내역 조회를 성공했습니다.", reviewList);
    }

    // -> 잘못된 접근 막기
    @PostMapping("")
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse createReview(
        @AuthenticationPrincipal CustomUserDetails customUserDetails,
        @RequestBody CreateReviewRequestDto createReviewRequestDto,
        HttpServletRequest request
    ) {
        Long userId = customUserDetails.getUserId();
        Review review = reviewService.createReview(userId, createReviewRequestDto, request);
        return SuccessResponse.success("리뷰 작성 완료!", review);
    }

    // -> create랑 같은결
    @PutMapping("/{reviewId}")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse updateReview(
        @AuthenticationPrincipal CustomUserDetails customUserDetails,
        @RequestBody UpdateReviewRequestDto updateReviewRequestDto, // DTO 만들기
        @PathVariable("reviewId") Long reviewId,
        HttpServletRequest request
    ) {
        Long userId = customUserDetails.getUserId();
        reviewService.updateReview(userId, reviewId, updateReviewRequestDto, request);
        return SuccessResponse.success("리뷰 수정 성공!", null);
    }

    @DeleteMapping("/{reviewId}")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse deleteReview(
        @AuthenticationPrincipal CustomUserDetails customUserDetails,
        @PathVariable("reviewId") Long reviewId,
        HttpServletRequest request
    ) {
        Long userId = customUserDetails.getUserId();
        reviewService.deleteReview(userId, reviewId, request);
        return SuccessResponse.success("리뷰 삭제 성공!", null);
    }

    @PostMapping("/{reviewId}/likes")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse likeReview(
        @AuthenticationPrincipal CustomUserDetails customUserDetails,
        @PathVariable("reviewId") Long reviewId
    ) {
        Long userId = customUserDetails.getUserId();
        LikeReviewResponseDto likeReviewResponseDto = reviewService.likeReview(userId, reviewId);
        return SuccessResponse.success("좋아요 기능 성공!", likeReviewResponseDto);
    }

    @GetMapping("/{campaignProblemId}/matches")
    public SuccessResponse getReviewMatches(
        @AuthenticationPrincipal CustomUserDetails customUserDetails,
        @PathVariable Long campaignProblemId
    ) {
        ReviewMatchResponseDto reviewMatchResponseDto = reviewService.getReviewMatches(
            customUserDetails.getUserId(), campaignProblemId);
        return SuccessResponse.success("리뷰 매칭 정보 조회 성공!", reviewMatchResponseDto);
    }

    @GetMapping("/lists/require")
    public SuccessResponse getRequireReviews(
        @AuthenticationPrincipal CustomUserDetails customUserDetails,
        @RequestParam(value = "sortBy", defaultValue = "endDate") String sortBy,
        @RequestParam(value = "sortDirection", defaultValue = "asc") String sortDirection,
        @RequestParam(value = "limit", defaultValue = "10") Integer limit,
        @RequestParam(value = "offset", defaultValue = "0") Integer offset
    ) {
        PageRequestDto pageRequestDto = PageRequestDto.builder()
            .limit(limit)
            .offset(offset)
            .sortBy(sortBy)
            .sortDirection(sortDirection)
            .build();

        PageResponseDto<RequireReviewResponseDto> myRequireReviews = reviewService.getRequireReviews(
            customUserDetails.getUserId(), pageRequestDto);

        return SuccessResponse.success("내 요구된 리뷰 조회 성공!", myRequireReviews);
    }

    @GetMapping("/lists/receive")
    public SuccessResponse getMyReceiveReviews(
        @AuthenticationPrincipal CustomUserDetails customUserDetails,
        @RequestParam(value = "sortBy", defaultValue = "createdAt") String sortBy,
        @RequestParam(value = "sortDirection", defaultValue = "desc") String sortDirection,
        @RequestParam(value = "limit", defaultValue = "10") Integer limit,
        @RequestParam(value = "offset", defaultValue = "0") Integer offset
        ) {

        PageRequestDto pageRequestDto = PageRequestDto.builder()
            .limit(limit)
            .offset(offset)
            .sortBy(sortBy)
            .sortDirection(sortDirection)
            .build();

        PageResponseDto<MyReviewResponseDto> myReceiveReviews = reviewService.getMyReceiveReviews(
            customUserDetails.getUserId(), pageRequestDto);

        return SuccessResponse.success("내가 받은 리뷰 조회 성공!", myReceiveReviews);
    }

    @GetMapping("lists/done")
    public SuccessResponse getMyWrittenReviews( @AuthenticationPrincipal CustomUserDetails customUserDetails,
        @RequestParam(value = "sortBy", defaultValue = "createdAt") String sortBy,
        @RequestParam(value = "sortDirection", defaultValue = "desc") String sortDirection,
        @RequestParam(value = "limit", defaultValue = "10") Integer limit,
        @RequestParam(value = "offset", defaultValue = "0") Integer offset
    ) {

        PageRequestDto pageRequestDto = PageRequestDto.builder()
            .limit(limit)
            .offset(offset)
            .sortBy(sortBy)
            .sortDirection(sortDirection)
            .build();

        PageResponseDto<MyReviewResponseDto> myReceiveReviews = reviewService.getMyWrittenReviews(
            customUserDetails.getUserId(), pageRequestDto);

        return SuccessResponse.success("내가 작성한 리뷰 조회 성공!", myReceiveReviews);
    }
}
