package ssafy.project.alkkagi.campaign.entity;

import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class CampaignUser {

    private Long id;

    private CampaignUserStatus campaignUserStatus;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private Long penaltyCount;

    private Long campaignId;

    private Long userId;

}
