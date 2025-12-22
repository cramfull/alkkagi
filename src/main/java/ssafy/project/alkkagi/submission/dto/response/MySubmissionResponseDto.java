package ssafy.project.alkkagi.submission.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ssafy.project.alkkagi.campaign.entity.Campaign;
import ssafy.project.alkkagi.problem.entity.Problem;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MySubmissionResponseDto {
    private SubmissionDetailResponseDto submission;
    private Problem problem;
    private Campaign campaign;
}