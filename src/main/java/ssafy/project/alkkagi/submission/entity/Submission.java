package ssafy.project.alkkagi.submission.entity;

import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class Submission {

    private Long id;

    private String language;

    private String code;

    private Long execTime;

    private Long memory;

    private String strategy;

    private Boolean isSuccess;

    @Builder.Default
    private Long viewCount = 0L;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private Long userId;

    private Long campaignProblemId;

}
