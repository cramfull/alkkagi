package ssafy.project.alkkagi.campaign.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ssafy.project.alkkagi.campaign.dto.response.CampaignDetailResponseDto;
import ssafy.project.alkkagi.campaign.dto.response.CampaignProblemResponseDto;
import ssafy.project.alkkagi.campaign.entity.Campaign;
import ssafy.project.alkkagi.campaign.entity.CampaignUser;
import ssafy.project.alkkagi.campaign.entity.CampaignUserStatus;
import ssafy.project.alkkagi.campaign.repository.CampaignMapper;
import ssafy.project.alkkagi.campaign.repository.CampaignUserMapper;
import ssafy.project.alkkagi.campaign.service.CampaignService;
import ssafy.project.alkkagi.commons.constant.Constant;
import ssafy.project.alkkagi.commons.dto.PageInfo;
import ssafy.project.alkkagi.commons.dto.PageRequestDto;
import ssafy.project.alkkagi.commons.dto.PageResponseDto;
import ssafy.project.alkkagi.commons.dto.SortInfo;
import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;
import ssafy.project.alkkagi.commons.utils.S3Service;
import ssafy.project.alkkagi.user.entity.UserRole;
import ssafy.project.alkkagi.user.repository.UserMapper;

import java.time.LocalDateTime;
import java.util.List;

import ssafy.project.alkkagi.campaign.dto.request.CampaignProblemDeleteRequestDto;
import ssafy.project.alkkagi.campaign.dto.request.CampaignProblemsCreateRequestDto;

import ssafy.project.alkkagi.campaign.repository.CampaignProblemMapper;

import ssafy.project.alkkagi.user.entity.User;
import ssafy.project.alkkagi.user.service.impl.SecurityService;
import ssafy.project.alkkagi.user.service.jwt.JwtTokenProvider;


@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CampaignServiceImpl implements CampaignService {

    private final CampaignMapper campaignMapper;
    private final CampaignUserMapper campaignUserMapper;
    private final UserMapper userMapper;
    private final S3Service s3Service;
    private final CampaignProblemMapper campaignProblemMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final SecurityService securityService;

    @Override
    @Transactional(readOnly = true)
    public List<Campaign> findAll() {
        return campaignMapper.findAll();
    }

    @Override
    public void createCampaign(Long userId, Campaign campaign, MultipartFile file, HttpServletRequest request) {
        User user = userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("존재하는 유저가 없습니다.", ErrorCode.UNAUTHORIZED));

        if (!user.getUserRole().name().equals(UserRole.ADMIN.name())) {
            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), jwtTokenProvider.getIpFromRequest(request), "캠페인 생성 비정상 접근"
            );
            log.warn(securityWarning);
            throw new CustomException("캠페인 생성은 어드민만 관리할 수 있습니다. 잘못된 접근입니다.", ErrorCode.UNAUTHORIZED);
        }

        String thumbnailUrl = s3Service.uploadProfileImage(file, userId);
        campaignMapper.createCampaign(campaign);
        campaignMapper.updateThumbnail(campaign.getId(), thumbnailUrl);
    }

    @Override
    public Campaign updateCampaignImage(Long userId, Long campaignId, MultipartFile file) {

        UserRole userRole = userMapper.findUserRoleById(userId);

        if (!userRole.name().equals(UserRole.ADMIN.name())) {
            throw new CustomException("캠페인 생성은 어드민만 관리할 수 있습니다. 잘못된 접근입니다.", ErrorCode.UNAUTHORIZED);
        }

        Campaign campaign = campaignMapper.findById(campaignId)
                .orElseThrow(() -> new CustomException("존재하지 않는 캠페인입니다.", ErrorCode.BAD_REQUEST));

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
    public void deleteCampaign(Long userId, Long campaignId, HttpServletRequest request) {

        UserRole userRole = userMapper.findUserRoleById(userId);

        if (!userRole.name().equals(UserRole.ADMIN.name())) {
            throw new CustomException("캠페인 생성은 어드민만 관리할 수 있습니다. 잘못된 접근입니다.", ErrorCode.UNAUTHORIZED);
        }

        campaignMapper.deleteCampaign(campaignId);

    }

    @Override
    public void joinCampaign(Long userId, Long campaignId) {

        Campaign campaign = campaignMapper.findById(campaignId)
                .orElseThrow(() -> new CustomException("존재하지 않는 캠페인입니다.", ErrorCode.BAD_REQUEST));

        if (campaign.getStartDate().isBefore(LocalDateTime.now())) {
            throw new CustomException("이미 시작된 캠페인은 참여할 수 없습니다.", ErrorCode.BAD_REQUEST);
        }

        if (campaign.getCapacity() >= Constant.LIMIT_CAMPAIGN_CAPACITY) {
            throw new CustomException(String.format("캠페인의 정원은 %d명을 넘을 수 없습니다.", Constant.LIMIT_CAMPAIGN_CAPACITY), ErrorCode.BAD_REQUEST);
        }

        if (campaignUserMapper.existsByUserIdAndCampaignId(userId, campaignId)) {
            throw new CustomException("이미 참여 중인 캠페인입니다.", ErrorCode.BAD_REQUEST);
        }

        CampaignUser campaignUser = CampaignUser.builder()
                .userId(userId)
                .campaignId(campaignId)
                .campaignUserStatus(CampaignUserStatus.ACTIVE)
                .penaltyCount(Constant.DEFAULT_PENALTY_COUNT)
                .createdAt(LocalDateTime.now())
                .modifiedAt(LocalDateTime.now())
                .build();

        campaignUserMapper.joinCampaign(campaignUser);
    }

    @Override
    public void withdrawCampaign(Long userId, Long campaignId) {

        campaignMapper.findById(campaignId)
                .orElseThrow(() -> new CustomException("존재하지 않는 캠페인입니다.", ErrorCode.BAD_REQUEST));

        if (!campaignUserMapper.existsByUserIdAndCampaignId(userId, campaignId)) {
            throw new CustomException("캠페인에 참여중인 유저가 아닙니다.", ErrorCode.BAD_REQUEST);
        }

        campaignUserMapper.withdrawCampaign(userId, campaignId);
    }

    @Override
    public void addCampaignProblems(Long userId, Long campaignId,
                                    CampaignProblemsCreateRequestDto campaignProblemsCreateRequestDto,
                                    HttpServletRequest request) {
        User user = userMapper.findById(userId).orElseThrow(() -> new CustomException("존재하지 않는 회원입니다.",
                ErrorCode.USER_NOT_FOUND));

        String clientIp = jwtTokenProvider.getIpFromRequest(request);

        if (!user.getUserRole().name().equals(UserRole.ADMIN.name())) {
            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), clientIp, "캠페인 문제 생성 비정상 접근"
            );
            log.warn(securityWarning);
            throw new CustomException(securityWarning, ErrorCode.FORBIDDEN);
        }

        campaignProblemMapper.insertCampaignProblems(campaignId, campaignProblemsCreateRequestDto);
    }

    @Override
    public void deleteCampaignProblems(Long userId, Long campaignId, Long problemId, HttpServletRequest request) {

        User user = userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("존재하는 유저가 없습니다.", ErrorCode.UNAUTHORIZED));

        String ip = jwtTokenProvider.getIpFromRequest(request);

        if (securityService.isBlacklistedUser(userId, ip)) {
            log.warn("블랙리스트 유저가 회원가입을 시도하고 있습니다. : {}", ip);
            throw new CustomException("해당 IP는 차단되었습니다. 관리자에게 문의하세요.", ErrorCode.FORBIDDEN);
        }

        if (!user.getUserRole().name().equals(UserRole.ADMIN.name())) {
            String ip = jwtTokenProvider.getIpFromRequest(request);
            String reason = "캠페인 문제 삭제 비정상 접근";

            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), ip, reason
            );
            log.warn(securityWarning);

            // [추가] 잘못된 접근 기록
            securityService.recordFailedAccess(userId, ip, reason);

            throw new CustomException("오직 ADMIN 권한만 사용할 수 있습니다.", ErrorCode.FORBIDDEN);
        }

        campaignProblemMapper.deleteCampaignProblems(campaignId, problemId);
    }

    @Override
    public PageResponseDto<CampaignProblemResponseDto> getAllCampaignProblems(Long userId,
                                                                              Long campaignId,
                                                                              PageRequestDto pageRequestDto) {
        // user 검증
        userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("존재하지 않는 회원입니다.", ErrorCode.USER_NOT_FOUND));
        // 캠페인 문제 리스트 조회

        List<CampaignProblemResponseDto> campaignProblemResponseDtoList = campaignProblemMapper.getAllCampaignProblems(
                userId,
                campaignId,
                pageRequestDto.getLimit(), pageRequestDto.getOffset(),
                pageRequestDto.getSortBy(), pageRequestDto.getSortDirection());
        // 페이지 계산용 총 개수 조회
        long totalCount = campaignProblemMapper.countCampaignProblems(campaignId);

        PageInfo pageInfo = new PageInfo(pageRequestDto.getOffset() / pageRequestDto.getLimit(),
                pageRequestDto.getLimit(), totalCount);
        SortInfo sortInfo = new SortInfo(pageRequestDto.getSortBy(),
                pageRequestDto.getSortDirection());
        return PageResponseDto.of(campaignProblemResponseDtoList, pageInfo, sortInfo);
    }

    @Override
    public CampaignDetailResponseDto getDetailCampaignInfo(Long campaignId, Long userId) {
        Campaign campaign = campaignMapper.findById(campaignId)
                .orElseThrow(() -> new CustomException("존재하지 않는 캠페인입니다.", ErrorCode.BAD_REQUEST));

        Boolean isParticipated = campaignUserMapper.existsByUserIdAndCampaignId(userId, campaignId);

        return CampaignDetailResponseDto.from(
                campaign,
                isParticipated
        );
    }

    @Override
    public CampaignUserStatus getCampaignUserStatus(Long userId, Long campaignId) {
        if (!campaignUserMapper.existsByUserIdAndCampaignId(userId, campaignId)) {
            return CampaignUserStatus.WITHDRAW;
        }

        return campaignUserMapper.getCampaignUserStatus(userId, campaignId);
    }

}

