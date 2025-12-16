package ssafy.project.alkkagi.review.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;
import ssafy.project.alkkagi.review.dto.request.CreateReviewRequestDto;
import ssafy.project.alkkagi.review.dto.request.UpdateReviewRequestDto;
import ssafy.project.alkkagi.review.entity.Review;
import ssafy.project.alkkagi.review.repository.ReviewMapper;
import ssafy.project.alkkagi.review.service.ReviewService;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;

    @Override
    public void createReview(Long userId, CreateReviewRequestDto dto) {

//        boolean isParticipant = reviewMapper.canUserReview(userId, dto.getSubmissionId());
//        if(!isParticipant) {
//            throw new CustomException("캠페인에 참여한 사용자만 리뷰를 제출 할 수 있습니다.", ErrorCode.BAD_REQUEST);
//        } -> 일단 대기

        Review response = Review.builder()
                .userId(userId)
                .submissionId(dto.getSubmissionId())
                .content(dto.getContent())
                .codeLine(dto.getCodeLine())
                .parentReviewId(dto.getParentReviewId())
                .likeCount(0L)
                .createdAt(LocalDateTime.now())
                .modifiedAt(LocalDateTime.now())
                .build();

        reviewMapper.createReview(response);
    }

    @Override
    public void updateReview(Long userId, Long reviewId, UpdateReviewRequestDto updateReviewRequestDto) {
        Review review = reviewMapper.findById(reviewId)
                .orElseThrow(() -> new CustomException("존재하지 않는 리뷰입니다.", ErrorCode.BAD_REQUEST));

        if(!review.getUserId().equals(userId)) {
            throw new CustomException("본인의 리뷰만 수정할 수 있습니다.", ErrorCode.ACCESS_DENIED);
        }

        review.updateReview(updateReviewRequestDto.getContent(), updateReviewRequestDto.getCodeLine());
        reviewMapper.updateReview(review);
    }

}
