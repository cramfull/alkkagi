package ssafy.project.alkkagi.review.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.review.dto.response.ReviewResponseDto;
import ssafy.project.alkkagi.commons.dto.PageRequestDto;
import ssafy.project.alkkagi.review.dto.response.MyReviewResponseDto;
import ssafy.project.alkkagi.review.dto.response.RequireReviewResponseDto;
import ssafy.project.alkkagi.review.entity.Review;

import java.util.List;
import java.util.Optional;
import ssafy.project.alkkagi.submission.entity.ReviewMatch;

// C R U D
@Mapper
public interface ReviewMapper {

    List<ReviewResponseDto> findAllReviewsInSubmission(Long submissionId);

    void createReview(Review review);

    boolean canUserReview(Long userId, Long submissionId);

    Optional<Review> findById(Long id);

    void updateReview(Review review);

    void deleteReview(Long reviewId);

    boolean existsReviewLikeUser(@Param("userId") Long userId, @Param("reviewId") Long reviewId);

    void insertReviewReaction(@Param("userId") Long userId, @Param("reviewId") Long reviewId);

    void deleteReviewReaction(@Param("userId") Long userId, @Param("reviewId") Long reviewId);

    void increaseLikeCount(Long reviewId);

    void decreaseLikeCount(Long reviewId);

    List<RequireReviewResponseDto> getRequireReviews(@Param("userId") Long userId,
        @Param("pageDto") PageRequestDto pageDto
    );

    long countMyRequireReviews(@Param("userId") Long userId);

    List<MyReviewResponseDto> findReceivedReviews(
        @Param("userId") Long userId,
        @Param("pageRequest") PageRequestDto pageRequestDto
    );

    long countReceivedReviews(@Param("userId") Long userId);

    List<MyReviewResponseDto> findWrittenReviews(
        @Param("userId") Long userId,
        @Param("pageRequest") PageRequestDto pageRequestDto
    );

    // 2. 내가 쓴 리뷰 전체 카운트
    long countWrittenReviews(@Param("userId") Long userId);
}
