package ssafy.project.alkkagi.review.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class CreateReviewRequestDto {

    private Long submissionId;
    private Long parentReviewId;
    private Long codeLine;
    private String content;

}


