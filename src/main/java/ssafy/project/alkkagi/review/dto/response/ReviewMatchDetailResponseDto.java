package ssafy.project.alkkagi.review.dto.response;

import ssafy.project.alkkagi.submission.dto.response.SubmissionDetailResponseDto;
import ssafy.project.alkkagi.user.dto.response.UserInfoResponseDto;

public record ReviewMatchDetailResponseDto (
    SubmissionDetailResponseDto submissionDetailResponseDto,
    UserInfoResponseDto userInfoResponseDto
){

}
