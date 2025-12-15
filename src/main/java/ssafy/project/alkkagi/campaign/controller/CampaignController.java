package ssafy.project.alkkagi.campaign.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ssafy.project.alkkagi.campaign.entity.Campaign;
import ssafy.project.alkkagi.campaign.service.CampaignService;
import ssafy.project.alkkagi.commons.dto.SuccessResponse;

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
}
