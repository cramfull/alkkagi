package ssafy.project.alkkagi.submission.entity;

import lombok.*;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class ReviewMatch {

    private Long id;

    private Boolean isDone;

    private Long reviewerId;

    private Long revieweeId;

    private Long revieweeSubmissionId;

}
