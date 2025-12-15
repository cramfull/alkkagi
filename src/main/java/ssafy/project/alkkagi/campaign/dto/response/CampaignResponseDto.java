package ssafy.project.alkkagi.campaign.dto.response;

import ssafy.project.alkkagi.campaign.entity.Campaign;

import java.time.LocalDateTime;

public record CampaignResponseDto(
        Long id,
        String title,
        String description,
        String thumbnail,
        Long capacity,
        LocalDateTime startDate,
        LocalDateTime endDate,
        LocalDateTime createdAt,
        LocalDateTime modifiedAt
        ) {
    public static CampaignResponseDto from(Campaign campaign) {
        return new CampaignResponseDto(
                campaign.getId(),
                campaign.getTitle(),
                campaign.getDescription(),
                campaign.getThumbnail(),
                campaign.getCapacity(),
                campaign.getStartDate(),
                campaign.getEndDate(),
                campaign.getCreatedAt(),
                campaign.getModifiedAt()
        );
    }
}
