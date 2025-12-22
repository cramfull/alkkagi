package ssafy.project.alkkagi.review.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.review.dto.response.ReviewResponseDto;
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
}
