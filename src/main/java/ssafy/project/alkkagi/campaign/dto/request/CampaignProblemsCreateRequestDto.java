package ssafy.project.alkkagi.campaign.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.List;

import lombok.*;

@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CampaignProblemsCreateRequestDto {

        @NotNull
        List<CampaignProblemRequestDto> problems;
    }




