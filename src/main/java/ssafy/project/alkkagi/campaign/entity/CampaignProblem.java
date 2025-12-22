package ssafy.project.alkkagi.campaign.entity;

import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class CampaignProblem {

    private Long id;

    private Long participantCount;

    private Long submissionCount;

    private Long solvedCount;

    private Long viewCount;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private Long campaignId;

    private Long problemId;

    @Builder.Default
    private Boolean isMatched = Boolean.FALSE;
}
