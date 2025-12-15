package ssafy.project.alkkagi.campaign.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ssafy.project.alkkagi.campaign.entity.Campaign;
import ssafy.project.alkkagi.campaign.repository.CampaignMapper;
import ssafy.project.alkkagi.campaign.service.CampaignService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CampaignServiceImpl implements CampaignService {

    private final CampaignMapper campaignMapper;

    @Override
    @Transactional(readOnly = true)
    public List<Campaign> findAll() {
        return campaignMapper.findAll();
    }

}

