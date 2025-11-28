package ssafy.project.alkkagi.campaign.entity;

import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class CampaignProblems {

    private Long id;

    private Long participantCount;

    private Long submissionCount;

    private Long solvedCount;

    private Long viewCount;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private Long programId;

    private Long problemId;

}
