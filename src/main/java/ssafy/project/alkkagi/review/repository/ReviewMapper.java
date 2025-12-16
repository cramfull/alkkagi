package ssafy.project.alkkagi.review.repository;

import org.apache.ibatis.annotations.Mapper;
import ssafy.project.alkkagi.review.entity.Review;

// C R U D
@Mapper
public interface ReviewMapper {

    void createReview(Review review);

    boolean canUserReview(Long userId, Long submissionId);
}
