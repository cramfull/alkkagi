package ssafy.project.alkkagi.campaign.entity;

import jakarta.annotation.Nullable;
import lombok.*;
import ssafy.project.alkkagi.campaign.service.impl.CampaignServiceImpl;
import ssafy.project.alkkagi.commons.constant.Constant;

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
    private String thumbnail = Constant.DEFAULT_THUMBNAIL_IMAGE_URL;

    private Long capacity;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

}
