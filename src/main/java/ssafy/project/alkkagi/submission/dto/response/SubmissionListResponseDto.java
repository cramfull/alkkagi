package ssafy.project.alkkagi.submission.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubmissionListResponseDto {
    private Long submissionId;
    private String title;           // 문제 제목 (Problems 조인)
    private String platform;        // 플랫폼 (Problems 조인)
    private String language;        // 언어
    private Boolean isSuccess;      // 성공 여부
    private LocalDateTime createdAt;// 제출일
}
