package ssafy.project.alkkagi.campaign.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.campaign.entity.CampaignUser;

// C R U
@Mapper
public interface CampaignUserMapper {

    void joinCampaign(CampaignUser campaignUser);

    void withdrawCampaign(@Param("userId") Long userId, @Param("campaignId") Long campaignId);

    boolean existsByUserIdAndCampaignId(@Param("userId") Long userId, @Param("campaignId") Long campaignId);
}
