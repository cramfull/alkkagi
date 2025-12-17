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
public class UpdateReviewRequestDto {

    private Long codeLine;

    @NotNull(message = "빈내용으로 수정할 수 없습니다.")
    private String content;
}
