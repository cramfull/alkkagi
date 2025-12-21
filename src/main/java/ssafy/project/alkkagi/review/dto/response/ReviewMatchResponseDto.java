package ssafy.project.alkkagi.review.dto.response;

import java.util.List;

public record ReviewMatchResponseDto (
    List<ReviewMatchDetailResponseDto> reviewerList,
    List<ReviewMatchDetailResponseDto> revieweeList,
    ReviewMatchDetailResponseDto myReview
){

}
