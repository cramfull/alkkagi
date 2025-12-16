package ssafy.project.alkkagi.review.service;

import ssafy.project.alkkagi.review.dto.request.CreateReviewRequestDto;

public interface ReviewService {

    void createReview(Long userId, CreateReviewRequestDto dto);

}
