package ssafy.project.alkkagi.campaign.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.campaign.entity.Campaign;

import java.util.List;

// C R U D
@Mapper
public interface CampaignMapper {
    List<Campaign> findAll(); // R

    void createCampaign(Campaign campaign); // C

    Campaign updateCampaign(Long campaignId); // U

    void deleteCampaign(Long campaignId); // D

    void updateThumbnail(@Param("id") Long id, @Param("thumbnail") String thumbnail);
}
