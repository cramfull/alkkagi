package ssafy.project.alkkagi.submission.dto.response;

import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ssafy.project.alkkagi.submission.entity.Submission;
import ssafy.project.alkkagi.user.dto.response.UserInfoResponseDto;

@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UserSubmissionResponseDto {
    private Submission submission;
    private UserInfoResponseDto user;
}
