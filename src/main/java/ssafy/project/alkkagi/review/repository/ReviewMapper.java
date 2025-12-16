package ssafy.project.alkkagi.review.repository;

import org.apache.ibatis.annotations.Mapper;
import ssafy.project.alkkagi.review.entity.Review;

import java.util.Optional;

// C R U D
@Mapper
public interface ReviewMapper {

    void createReview(Review review);

    boolean canUserReview(Long userId, Long submissionId);

    Optional<Review> findById(Long id);

    void updateReview(Review review);
}
