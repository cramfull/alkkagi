package ssafy.project.alkkagi.review.dto.response;

import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ssafy.project.alkkagi.problem.entity.DifficultyType;
import ssafy.project.alkkagi.problem.entity.PlatformType;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MyReviewResponseDto {
    // 리뷰
    private Long reviewId;
    private String content;
    private Long likeCount;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    // 유저(작성자)
    private String nickname;
    // 캠페인 이름
    private String campaignTitle;
    // 제출 정보
    private Long submissionId;
    // 문제 정보
    private String problemTitle;
    private PlatformType problemPlatform;
    private DifficultyType problemDifficulty;
    private String problemNo;
}
