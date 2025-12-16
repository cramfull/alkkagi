package ssafy.project.alkkagi.campaign.entity;

import jakarta.annotation.Nullable;
import lombok.*;
import ssafy.project.alkkagi.campaign.service.impl.CampaignServiceImpl;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class Campaign {

    private Long id;

    private String title;

    private String description;

    @Builder.Default
    private String thumbnail = CampaignServiceImpl.DEFAULT_THUMBNAIL_IMAGE_URL; // 이조차 레전드방법.

    private Long capacity;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

}
