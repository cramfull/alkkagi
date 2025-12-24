package ssafy.project.alkkagi.campaign.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ssafy.project.alkkagi.campaign.dto.response.CampaignDetailResponseDto;
import ssafy.project.alkkagi.campaign.entity.Campaign;
import ssafy.project.alkkagi.campaign.entity.CampaignUserStatus;
import ssafy.project.alkkagi.campaign.repository.CampaignUserMapper;
import ssafy.project.alkkagi.campaign.service.CampaignService;
import ssafy.project.alkkagi.commons.dto.PageRequestDto;
import ssafy.project.alkkagi.commons.dto.SuccessResponse;
import ssafy.project.alkkagi.user.service.security.CustomUserDetails;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ssafy.project.alkkagi.campaign.dto.request.CampaignProblemDeleteRequestDto;
import ssafy.project.alkkagi.campaign.dto.request.CampaignProblemsCreateRequestDto;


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

    // 에러 어드민 로그 수집
    @PostMapping("") // ADMIN
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse createCampaignByAdmin(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @RequestPart Campaign campaign,
            @RequestPart("thumbnail") MultipartFile file,
            HttpServletRequest request) {
        Long userId = customUserDetails.getUserId();
        campaignService.createCampaign(userId, campaign, file, request);
        return SuccessResponse.success("캠페인 생성 성공", null);
    }

    @PutMapping("/{campaignId}") // ADMIN
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse updateCampaignImageByAdmin(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @PathVariable("campaignId") Long campaignId,
            @RequestPart("thumbnail") MultipartFile file,
            HttpServletRequest request) {
        Long userId = customUserDetails.getUserId();
        Campaign campaign = campaignService.updateCampaignImage(userId, campaignId, file);
        return SuccessResponse.success("캠페인 이미지 수정 성공", campaign);
    }

    @DeleteMapping("/{campaignId}") // ADMIN
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse deleteCampaignByAdmin(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @PathVariable("campaignId") Long campaignId,
            HttpServletRequest request) {
        Long userId = customUserDetails.getUserId();
        campaignService.deleteCampaign(userId, campaignId, request);
        return SuccessResponse.success("캠페인 삭제 성공", null);
    }

    @GetMapping("/join/{campaignId}")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse joinCampaign(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @PathVariable("campaignId") Long campaignId) {
        System.out.println("캠페인 참여 요청");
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

    // 에러 어드민 로그 수집
    @PostMapping("/{campaignId}/problems")
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse addCampaignProblems(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @PathVariable Long campaignId,
            @RequestBody @Valid CampaignProblemsCreateRequestDto campaignProblemsCreateRequestDto,
            HttpServletRequest request) {

        campaignService.addCampaignProblems(customUserDetails.getUserId(), campaignId, campaignProblemsCreateRequestDto, request);
        return SuccessResponse.success("캠페인 문제 추가 성공", null);
    }

    // 에러 어드민 로그 수집
    @DeleteMapping("/{campaignId}/problems/{problemId}")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse deleteCampaignProblems(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @PathVariable Long campaignId,
            @PathVariable Long problemId,
            HttpServletRequest request) {
        campaignService.deleteCampaignProblems(customUserDetails.getUserId(), campaignId,
                problemId, request);
        return SuccessResponse.success("캠페인 문제 삭제 성공", null);
    }

    @GetMapping("/{campaignId}/problems/lists")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse getAllCampaignProblems(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @PathVariable Long campaignId,
            @RequestParam(value = "sortBy", defaultValue = "startDate") String sortBy,
            @RequestParam(value = "sortDirection", defaultValue = "ASC") String sortDirection,
            @RequestParam(value = "limit", defaultValue = "40") Integer limit,
            @RequestParam(value = "offset", defaultValue = "0") Integer offset
    ) {
        PageRequestDto pageRequestDto = PageRequestDto.builder().limit(limit).offset(offset)
                .sortBy(sortBy).sortDirection(sortDirection).build();
        return SuccessResponse
                .success("켐페인 문제 리스트 조회 성공", campaignService.getAllCampaignProblems(customUserDetails.getUserId(), campaignId, pageRequestDto));
    }

    @GetMapping("/{campaignId}")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse getCampaignDetail(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @PathVariable("campaignId") Long campaignId
    ) {
        Long userId = customUserDetails.getUserId();
        CampaignDetailResponseDto campaignDetailResponseDto = campaignService.getDetailCampaignInfo(campaignId, userId);
        return SuccessResponse.success("캠페인 조회 성공", campaignDetailResponseDto);
    }

    @GetMapping("/{campaignId}/users/status")
    public SuccessResponse getCampaignUserStatus(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @PathVariable("campaignId") Long campaignId) {
        CampaignUserStatus campaignUserStatus = campaignService.getCampaignUserStatus(
                customUserDetails.getUserId(), campaignId);
        return SuccessResponse.success("캠페인 유저 상태 조회 성공.",
                Map.of("campaignUserStatus", campaignUserStatus));
    }
}
