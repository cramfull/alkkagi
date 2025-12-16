package ssafy.project.alkkagi.campaign.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ssafy.project.alkkagi.campaign.entity.Campaign;
import ssafy.project.alkkagi.campaign.entity.CampaignUser;
import ssafy.project.alkkagi.campaign.entity.CampaignUserStatus;
import ssafy.project.alkkagi.campaign.repository.CampaignMapper;
import ssafy.project.alkkagi.campaign.repository.CampaignUserMapper;
import ssafy.project.alkkagi.campaign.service.CampaignService;
import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;
import ssafy.project.alkkagi.commons.utils.S3Service;
import ssafy.project.alkkagi.user.entity.UserRole;
import ssafy.project.alkkagi.user.repository.UserMapper;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CampaignServiceImpl implements CampaignService {

    public final static String DEFAULT_THUMBNAIL_IMAGE_URL = "https://d3ud9ocg2cusae.cloudfront.net/alkkagi/5/28779c64-0787-4a82-b6c1-c02ccf74586c.jpeg";

    private final CampaignMapper campaignMapper;
    private final CampaignUserMapper campaignUserMapper;
    private final UserMapper userMapper;
    private final S3Service s3Service;

    @Override
    @Transactional(readOnly = true)
    public List<Campaign> findAll() {
        return campaignMapper.findAll();
    }

    @Override
    public void createCampaign(Long userId, Campaign campaign, MultipartFile file) {
        UserRole userRole = userMapper.findUserRoleById(userId);

        if (!userRole.name().equals("ADMIN")) {
            throw new CustomException("캠페인 생성은 어드민만 관리할 수 있습니다. 잘못된 접근입니다.", ErrorCode.UNAUTHORIZED);
        }

        String thumbnailUrl = s3Service.uploadProfileImage(file, userId);
        campaignMapper.createCampaign(campaign);
        campaignMapper.updateThumbnail(campaign.getId(), thumbnailUrl);
    }

    @Override
    public Campaign updateCampaignImage(Long userId, Long campaignId, MultipartFile file) {

        UserRole userRole = userMapper.findUserRoleById(userId);

        if (!userRole.name().equals("ADMIN")) {
            throw new CustomException("캠페인 생성은 어드민만 관리할 수 있습니다. 잘못된 접근입니다.", ErrorCode.UNAUTHORIZED);
        }

        Campaign campaign = campaignMapper.findById(campaignId);

        String thumbnailUrl = s3Service.uploadProfileImage(file, userId);
        campaignMapper.updateThumbnail(campaignId, thumbnailUrl);

        return Campaign.builder()
                .title(campaign.getTitle())
                .description(campaign.getDescription())
                .thumbnail(thumbnailUrl)
                .capacity(campaign.getCapacity())
                .startDate(campaign.getStartDate())
                .endDate(campaign.getEndDate())
                .createdAt(campaign.getCreatedAt())
                .modifiedAt(campaign.getModifiedAt()) // 수정일 필요없겠다걍
                .build();
    }

    @Override
    public void deleteCampaign(Long userId, Long campaignId) {

        UserRole userRole = userMapper.findUserRoleById(userId);

        if (!userRole.name().equals("ADMIN")) {
            throw new CustomException("캠페인 생성은 어드민만 관리할 수 있습니다. 잘못된 접근입니다.", ErrorCode.UNAUTHORIZED);
        }

        campaignMapper.deleteCampaign(campaignId);

    }

    @Override
    public void joinCampaign(Long userId, Long campaignId) {

        if(campaignUserMapper.existsByUserIdAndCampaignId(userId, campaignId)) {
            throw new CustomException("이미 참여 중인 캠페인입니다.", ErrorCode.BAD_REQUEST);
        }

        CampaignUser campaignUser = CampaignUser.builder()
                .userId(userId)
                .campaignId(campaignId)
                .campaignUserStatus(CampaignUserStatus.ACTIVE)
                .penaltyCount(0L)
                .createdAt(LocalDateTime.now())
                .modifiedAt(LocalDateTime.now())
                .build();

        campaignUserMapper.joinCampaign(campaignUser);
    }

    @Override
    public void withdrawCampaign(Long userId, Long campaignId) {

        if(!campaignUserMapper.existsByUserIdAndCampaignId(userId, campaignId)) {
            throw new CustomException("캠페인에 참여중인 유저가 아닙니다.", ErrorCode.BAD_REQUEST);
        }

        campaignUserMapper.withdrawCampaign(userId, campaignId);
    }

}

