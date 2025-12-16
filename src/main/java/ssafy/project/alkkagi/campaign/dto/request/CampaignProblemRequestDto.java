package ssafy.project.alkkagi.campaign.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CampaignProblemRequestDto {
    @NotNull(message = "problemId는 필수 값입니다.")
    private Long problemId;
    @FutureOrPresent(message = "startDate는 현재 시간 이후여야 합니다.")
    private LocalDateTime startDate;
    @FutureOrPresent(message = "endDate는 현재 시간 이후여야 합니다.")
    private LocalDateTime endDate;
}
