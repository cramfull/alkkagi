package ssafy.project.alkkagi.campaign.dto.response;

import lombok.Getter;
import ssafy.project.alkkagi.campaign.entity.Campaign;

import java.time.LocalDateTime;

public record CampaignDetailResponseDto(
        Long id,
        String title,
        String description,
        String thumbnail,
        Long capacity,
        LocalDateTime startDate,
        LocalDateTime endDate,
        LocalDateTime createdAt,
        LocalDateTime modifiedAt,
        Long headCount,
        Boolean isParticipated
) {
    public static CampaignDetailResponseDto from(Campaign campaign, Long headCount, Boolean isParticipated) {
        return new CampaignDetailResponseDto(
                campaign.getId(),
                campaign.getTitle(),
                campaign.getDescription(),
                campaign.getThumbnail(),
                campaign.getCapacity(),
                campaign.getStartDate(),
                campaign.getEndDate(),
                campaign.getCreatedAt(),
                campaign.getModifiedAt(),
                headCount,
                isParticipated
        );
    }

}
