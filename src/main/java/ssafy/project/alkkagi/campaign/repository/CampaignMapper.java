package ssafy.project.alkkagi.campaign.repository;

import org.apache.ibatis.annotations.Mapper;
import ssafy.project.alkkagi.campaign.dto.response.CampaignResponseListDto;

// C R U D
@Mapper
public interface CampaignMapper {

    CampaignResponseListDto getAllCampaignLists();

}
