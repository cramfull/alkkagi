package ssafy.project.alkkagi.review.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ssafy.project.alkkagi.submission.dto.response.SubmissionDetailResponseDto;
import ssafy.project.alkkagi.user.dto.response.UserInfoResponseDto;

@Getter
@Setter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReviewMatchDetailResponseDto {
    @JsonIgnoreProperties
    private Long matchId;
    private SubmissionDetailResponseDto submissionDetailResponseDto;
    private UserInfoResponseDto userInfoResponseDto; // 리뷰어 정보

    public static ReviewMatchDetailResponseDto from( Long matchId,
        SubmissionDetailResponseDto submissionDetailResponseDto,
        UserInfoResponseDto userInfoResponseDto) {
        return new ReviewMatchDetailResponseDto(matchId,submissionDetailResponseDto, userInfoResponseDto);
    }
}