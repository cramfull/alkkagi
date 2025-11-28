package ssafy.project.alkkagi.review.entity;

import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class Review {

    private Long id;

    private String content;

    private Long codeLine;

    private Long likeCount;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private Long userId;

    private Long submissionId;

    private Long parentReviewId;

}
