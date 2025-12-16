package ssafy.project.alkkagi.campaign.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ssafy.project.alkkagi.campaign.entity.Campaign;
import ssafy.project.alkkagi.campaign.service.CampaignService;
import ssafy.project.alkkagi.commons.dto.SuccessResponse;
import ssafy.project.alkkagi.user.service.security.CustomUserDetails;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/campaigns")
public class CampaignController {

    private final CampaignService campaignService;

    @GetMapping("/lists")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse getAllCampaigns() {
        List<Campaign> campaignList = campaignService.findAll();
        return SuccessResponse.success("캠페인 리스트 조회 성공", campaignList);
    }

    @PostMapping("") // ADMIN
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse createCampaignByAdmin(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @RequestPart Campaign campaign,
            @RequestPart("thumbnail") MultipartFile file) {
        Long userId = customUserDetails.getUserId();
        campaignService.createCampaign(userId, campaign, file);
        return SuccessResponse.success("캠페인 생성 성공", null);
    }

    @PutMapping("/{campaignId}") // ADMIN
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse updateCampaignImageByAdmin(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @PathVariable("campaignId") Long campaignId,
            @RequestPart("thumbnail") MultipartFile file) {
        Long userId = customUserDetails.getUserId();
        Campaign campaign = campaignService.updateCampaignImage(userId, campaignId, file);
        return SuccessResponse.success("캠페인 이미지 수정 성공", campaign);
    }

    @DeleteMapping("/{campaignId}") // ADMIN
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse deleteCampaignByAdmin(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @PathVariable("campaignId") Long campaignId) {
        Long userId = customUserDetails.getUserId();
        campaignService.deleteCampaign(userId, campaignId);
        return SuccessResponse.success("캠페인 삭제 성공", null);
    }

    @GetMapping("/join/{campaignId}")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse joinCampaign(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @PathVariable("campaignId") Long campaignId) {

        Long userId = customUserDetails.getUserId();
        campaignService.joinCampaign(userId, campaignId);
        return SuccessResponse.success("캠페인 참여 성공", null);
    }

    @DeleteMapping("/withdraw/{campaignId}")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse withdrawCampaign(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @PathVariable("campaignId") Long campaignId) {

        Long userId = customUserDetails.getUserId();
        campaignService.withdrawCampaign(userId, campaignId);
        return SuccessResponse.success("캠페인 탈퇴 성공", null);
    }


}
