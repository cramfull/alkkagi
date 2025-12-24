package ssafy.project.alkkagi.review.entity;

import jakarta.annotation.Nullable;
import lombok.*;

import java.time.LocalDateTime;
import ssafy.project.alkkagi.notification.entity.NotificationInfo;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class Review implements NotificationInfo {

    private Long id;

    private String content;

    @Nullable
    private Long codeLine;

    private Long likeCount;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private Long userId;

    private Long submissionId;

    @Nullable
    private Long parentReviewId;

    public void updateReview(String content, Long codeLine) {
        this.content = content;
        this.codeLine = codeLine;
        this.modifiedAt = LocalDateTime.now();
    }

}
