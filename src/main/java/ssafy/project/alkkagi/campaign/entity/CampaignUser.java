package ssafy.project.alkkagi.campaign.entity;

import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class CampaignUser {

    private Long id;

    @Builder.Default
    private CampaignUserStatus campaignUserStatus = CampaignUserStatus.ACTIVE;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    @Builder.Default
    private Long penaltyCount = 0L;

    private Long campaignId;

    private Long userId;

}
