package ssafy.project.alkkagi.campaign.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ssafy.project.alkkagi.campaign.dto.response.CampaignResponseDto;
import ssafy.project.alkkagi.campaign.repository.CampaignMapper;
import ssafy.project.alkkagi.campaign.service.CampaignService;

@Service
@RequiredArgsConstructor
public class CampaignServiceImpl implements CampaignService {
    private final CampaignMapper campaignMapper;

    @Override
    @Transactional
    public CampaignResponseDto getAllCampaignsLists() {
        return null;
    }

}

