package ssafy.project.alkkagi.campaign.dto.response;

import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ssafy.project.alkkagi.problem.entity.Problem;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CampaignProblemResponseDto{
    private Long campaignProblemId;
    private Long participantCount;
    private Long submissionCount;
    private Long solvedCount;
    private Long viewCount;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Long campaignId;
    private boolean isSubmitted;
    private Problem problem;
}
