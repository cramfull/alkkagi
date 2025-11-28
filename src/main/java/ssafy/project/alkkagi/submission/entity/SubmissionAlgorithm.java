package ssafy.project.alkkagi.submission.entity;

import lombok.*;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class SubmissionAlgorithm {

    private Long id;

    private Long submissionId;

    private Long algorithmId;

}
