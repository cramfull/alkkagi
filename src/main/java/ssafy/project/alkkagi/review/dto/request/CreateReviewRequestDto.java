package ssafy.project.alkkagi.review.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class CreateReviewRequestDto {

    @NotNull(message = "제출 아이디는 필수입니다.")
    private Long submissionId;
    private Long parentReviewId;
    private Long codeLine;

    @NotNull(message = "빈 내용으로 추가할 수 없습니다.")
    private String content;

}


