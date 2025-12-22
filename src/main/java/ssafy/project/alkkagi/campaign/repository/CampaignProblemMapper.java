package ssafy.project.alkkagi.campaign.repository;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.campaign.dto.request.CampaignProblemsCreateRequestDto;
import ssafy.project.alkkagi.campaign.dto.response.CampaignProblemResponseDto;
import ssafy.project.alkkagi.campaign.entity.CampaignProblem;

// C R U D
@Mapper
public interface CampaignProblemMapper {

    long countCampaignProblems(Long campaignId);

    List<CampaignProblemResponseDto> getAllCampaignProblems(Long userId, Long campaignId, Integer limit, Integer offset, String sortBy, String sortDirection);

    void insertCampaignProblems(@Param("campaignId") Long campaignId, @Param("request")
    CampaignProblemsCreateRequestDto campaignProblemsCreateRequestDto);

    void deleteCampaignProblems(@Param("campaignId") Long campaignId, @Param("problemId") Long problemId);

    boolean existsProblemInCampaign(@Param("campaignId") Long campaignId, @Param("campaignProblemId") Long campaignProblemId);

    List<CampaignProblem> findPendingMatches();

    // 매칭 완료 처리
    void updateIsMatched(Long id);

    boolean existsCampaignProblem(Long campaignProblemId);
}
