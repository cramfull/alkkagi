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
import ssafy.project.alkkagi.user.entity.User;
import ssafy.project.alkkagi.user.repository.UserMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public List<Review> findReviewsInSubmission(Long submissionId) {
        List<Review> reviewList = reviewMapper.findAllReviewsInSubmission(submissionId);

        return reviewList.stream()
                .collect(Collectors.toUnmodifiableList()); // 방어적 복사? 인건가이거?
    }

    @Override
    public void createReview(Long userId, CreateReviewRequestDto dto) {

        boolean isParticipant = reviewMapper.canUserReview(userId, dto.getSubmissionId());
        if(!isParticipant) {
            throw new CustomException("캠페인에 참여한 사용자만 리뷰를 제출 할 수 있습니다.", ErrorCode.BAD_REQUEST);
        }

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

        if (!review.getUserId().equals(userId)) {
            throw new CustomException("본인의 리뷰만 수정할 수 있습니다.", ErrorCode.ACCESS_DENIED);
        }

        review.updateReview(updateReviewRequestDto.getContent(), updateReviewRequestDto.getCodeLine());
        reviewMapper.updateReview(review);
    }

    @Override
    public void deleteReview(Long userId, Long reviewId) {
        Review review = reviewMapper.findById(reviewId)
                .orElseThrow(() -> new CustomException("존재하지 않는 리뷰입니다.", ErrorCode.BAD_REQUEST));

        if (!review.getUserId().equals(userId)) {
            throw new CustomException("본인의 리뷰만 삭제할 수 있습니다.", ErrorCode.ACCESS_DENIED);
        }

        reviewMapper.deleteReview(reviewId);
    }

    @Override
    public boolean likeReview(Long userId, Long reviewId) {
        reviewMapper.findById(reviewId)
                .orElseThrow(() -> new CustomException("존재하는 리뷰가 없습니다.", ErrorCode.BAD_REQUEST));

        userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("존재하는 유저가 없습니다.", ErrorCode.BAD_REQUEST));

        boolean isExistsUserReactionInReview = reviewMapper.existsReviewLikeUser(userId, reviewId);

        if (isExistsUserReactionInReview) {
            reviewMapper.deleteReviewReaction(userId, reviewId);
            reviewMapper.decreaseLikeCount(reviewId);
            return false; // false날라가면 이미 좋아요가 눌린 상태이므로 좋아요 취소로 판단
        } else {
            reviewMapper.insertReviewReaction(userId, reviewId);
            reviewMapper.increaseLikeCount(reviewId);
            return true;
        }

    }

}
