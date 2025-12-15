package ssafy.project.alkkagi.campaign.repository;

import org.apache.ibatis.annotations.Mapper;
import ssafy.project.alkkagi.campaign.entity.Campaign;

import java.util.List;

// C R U D
@Mapper
public interface CampaignMapper {
    List<Campaign> findAll();
}
