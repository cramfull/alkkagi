package ssafy.project.alkkagi.submission.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ssafy.project.alkkagi.problem.entity.Problem;
import ssafy.project.alkkagi.submission.entity.Submission;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionProblemQueryDto {
    private Submission submission;
    private Problem problem;
}
