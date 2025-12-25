package ssafy.project.alkkagi.campaign.repository;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.campaign.entity.CampaignUser;
import ssafy.project.alkkagi.campaign.entity.CampaignUserStatus;

// C R U
@Mapper
public interface CampaignUserMapper {

    void joinCampaign(CampaignUser campaignUser);

    void withdrawCampaign(@Param("userId") Long userId, @Param("campaignId") Long campaignId);

    boolean existsByUserIdAndCampaignId(@Param("userId") Long userId, @Param("campaignId") Long campaignId);

    CampaignUserStatus getCampaignUserStatus(@Param("userId")Long userId, @Param("campaignId") Long campaignId);

    List<CampaignUser> findNoShowUsersByProblemId(
        @Param("campaignProblemId") Long campaignProblemId);

    void updatePenaltyAndStatus(@Param("userId") Long userId, @Param("campaignId") Long campaignId);

    long countActiveUser(@Param("campaignId") Long campaignId);
}
