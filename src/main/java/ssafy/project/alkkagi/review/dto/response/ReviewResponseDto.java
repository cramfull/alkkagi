package ssafy.project.alkkagi.review.dto.response;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ReviewResponseDto {
    private Long id;
    private String content;
    private Long codeLine;
    private Long likeCount;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    private Long userId;
    private Long submissionId;
    private Long parentReviewId;
    private String nickname;
    private String profileImage;
}
