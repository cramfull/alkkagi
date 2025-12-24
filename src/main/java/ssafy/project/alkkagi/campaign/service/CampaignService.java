package ssafy.project.alkkagi.campaign.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.multipart.MultipartFile;
import ssafy.project.alkkagi.campaign.dto.response.CampaignDetailResponseDto;
import ssafy.project.alkkagi.campaign.dto.response.CampaignProblemResponseDto;
import ssafy.project.alkkagi.campaign.entity.Campaign;
import ssafy.project.alkkagi.campaign.dto.request.CampaignProblemDeleteRequestDto;
import ssafy.project.alkkagi.campaign.dto.request.CampaignProblemsCreateRequestDto;

import java.util.List;

import ssafy.project.alkkagi.campaign.entity.CampaignUserStatus;
import ssafy.project.alkkagi.commons.dto.PageRequestDto;
import ssafy.project.alkkagi.commons.dto.PageResponseDto;

public interface CampaignService {

    List<Campaign> findAll();

    void createCampaign(Long userId, Campaign campaign, MultipartFile file, HttpServletRequest request);

    Campaign updateCampaignImage(Long userId, Long campaignId, MultipartFile file);

    void deleteCampaign(Long userId, Long campaignId, HttpServletRequest request);

    void joinCampaign(Long userId, Long campaignId);

    void withdrawCampaign(Long userId, Long campaignId);

    void addCampaignProblems(Long userId, Long campaignId, CampaignProblemsCreateRequestDto campaignProblemsCreateRequestDto, HttpServletRequest request);

    void deleteCampaignProblems(Long userId, Long campaignId,
                                Long problemId, HttpServletRequest request);

    PageResponseDto<CampaignProblemResponseDto> getAllCampaignProblems(Long userId, Long campaignId, PageRequestDto pageRequestDto);

    CampaignDetailResponseDto getDetailCampaignInfo(Long campaignId, Long userId);

    CampaignUserStatus getCampaignUserStatus(Long userId, Long campaignId);
}
