package ssafy.project.alkkagi.submission.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ssafy.project.alkkagi.problem.entity.Problem;
import ssafy.project.alkkagi.submission.entity.Submission;

@Getter
@AllArgsConstructor
public class SubmissionAIReviewEvent {

    private Submission submission;
    private Problem problem;
}
