package ssafy.project.alkkagi.campaign.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.campaign.dto.request.CampaignProblemDeleteRequestDto;
import ssafy.project.alkkagi.campaign.dto.request.CampaignProblemsCreateRequestDto;

// C R U D
@Mapper
public interface CampaignProblemMapper {


    void insertCampaignProblems(@Param("campaignId") Long campaignId, @Param("request")
    CampaignProblemsCreateRequestDto campaignProblemsCreateRequestDto);

    void deleteCampaignProblems(@Param("campaignId") Long campaignId, @Param("request")
    CampaignProblemDeleteRequestDto campaignProblemDeleteRequestDto);

    boolean existsProblemInCampaign(@Param("campaignId") Long campaignId, @Param("campaignProblemId") Long campaignProblemId);
}
