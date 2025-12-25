package ssafy.project.alkkagi.review.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ssafy.project.alkkagi.campaign.repository.CampaignProblemMapper;
import ssafy.project.alkkagi.commons.constant.Constant;
import ssafy.project.alkkagi.commons.dto.PageInfo;
import ssafy.project.alkkagi.commons.dto.PageRequestDto;
import ssafy.project.alkkagi.commons.dto.PageResponseDto;
import ssafy.project.alkkagi.commons.dto.SortInfo;
import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;
import ssafy.project.alkkagi.notification.aop.aspect.Notify;
import ssafy.project.alkkagi.notification.entity.NotificationType;
import ssafy.project.alkkagi.review.dto.request.CreateReviewRequestDto;
import ssafy.project.alkkagi.review.dto.request.UpdateReviewRequestDto;
import ssafy.project.alkkagi.review.dto.response.LikeReviewResponseDto;
import ssafy.project.alkkagi.review.dto.response.MyReviewResponseDto;
import ssafy.project.alkkagi.review.dto.response.RequireReviewResponseDto;
import ssafy.project.alkkagi.review.dto.response.ReviewMatchDetailResponseDto;
import ssafy.project.alkkagi.review.dto.response.ReviewMatchResponseDto;
import ssafy.project.alkkagi.review.dto.response.ReviewResponseDto;
import ssafy.project.alkkagi.review.entity.Review;
import ssafy.project.alkkagi.review.repository.ReviewMapper;
import ssafy.project.alkkagi.review.service.ReviewService;
import ssafy.project.alkkagi.submission.dto.response.SubmissionDetailResponseDto;
import ssafy.project.alkkagi.submission.entity.Algorithm;
import ssafy.project.alkkagi.submission.entity.Submission;
import ssafy.project.alkkagi.submission.repository.AlgorithmMapper;
import ssafy.project.alkkagi.submission.repository.ReviewMatchMapper;
import ssafy.project.alkkagi.submission.repository.SubmissionMapper;
import ssafy.project.alkkagi.user.dto.response.UserInfoResponseDto;
import ssafy.project.alkkagi.user.entity.User;
import ssafy.project.alkkagi.user.entity.UserRole;
import ssafy.project.alkkagi.user.repository.UserMapper;
import ssafy.project.alkkagi.user.service.impl.SecurityService;
import ssafy.project.alkkagi.user.service.jwt.JwtTokenProvider;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final ReviewMatchMapper reviewMatchMapper;
    private final UserMapper userMapper;
    private final CampaignProblemMapper campaignProblemMapper;
    private final SubmissionMapper submissionMapper;
    private final AlgorithmMapper algorithmMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final SecurityService securityService;
    private final ReviewValidator reviewValidator;

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponseDto> findReviewsInSubmission(Long submissionId, Long userId) {
        List<ReviewResponseDto> reviewList = reviewMapper.findAllReviewsInSubmission(submissionId);

        return reviewList.stream()
                .collect(Collectors.toUnmodifiableList()); // 방어적 복사? 인건가이거?
    }

    @Override
    @Notify(type = NotificationType.REVIEW_NEW)
    public Review createReview(Long userId, CreateReviewRequestDto dto, HttpServletRequest request) {

        User user = userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("존재하는 유저가 없습니다.", ErrorCode.UNAUTHORIZED));

        String ip = jwtTokenProvider.getIpFromRequest(request);

        securityService.accessDeniedBlackUser(userId, ip);

        reviewValidator.validateReviewContent(dto.getContent(), userId, ip);

        boolean isParticipant = reviewMapper.canUserReview(userId, dto.getSubmissionId());
        boolean isAdmin = userMapper.findUserRoleById(userId).equals(UserRole.ADMIN);
        if(!isParticipant && !isAdmin) {
            throw new CustomException("캠페인에 참여한 사용자만 리뷰를 제출 할 수 있습니다.", ErrorCode.BAD_REQUEST);
        }

        // 요구된 리뷰에 존재한다면 isDone으로 상태 변경
        reviewMatchMapper.updateIsDone(userId, dto.getSubmissionId());

        Review response = Review.builder()
                .userId(userId)
                .submissionId(dto.getSubmissionId())
                .content(dto.getContent())
                .codeLine(dto.getCodeLine())
                .parentReviewId(dto.getParentReviewId())
                .likeCount(0L)
                .createdAt(LocalDateTime.now())
                .modifiedAt(LocalDateTime.now())
                .build();

        reviewMapper.createReview(response);

        return response;
    }

    @Override
    @Notify(type = NotificationType.REVIEW_NEW)
    public void createReviewByBot(Long userId, CreateReviewRequestDto dto) {
        User user = userMapper.findById(userId)
            .orElseThrow(() -> new CustomException("존재하는 유저가 없습니다.", ErrorCode.UNAUTHORIZED));

        boolean isParticipant = reviewMapper.canUserReview(userId, dto.getSubmissionId());
        boolean isAdmin = userMapper.findUserRoleById(userId).equals(UserRole.ADMIN);
        if(!isParticipant && !isAdmin) {
            throw new CustomException("캠페인에 참여한 사용자만 리뷰를 제출 할 수 있습니다.", ErrorCode.BAD_REQUEST);
        }

        // 요구된 리뷰에 존재한다면 isDone으로 상태 변경
        reviewMatchMapper.updateIsDone(userId, dto.getSubmissionId());

        Review response = Review.builder()
            .userId(userId)
            .submissionId(dto.getSubmissionId())
            .content(dto.getContent())
            .codeLine(dto.getCodeLine())
            .parentReviewId(dto.getParentReviewId())
            .likeCount(0L)
            .createdAt(LocalDateTime.now())
            .modifiedAt(LocalDateTime.now())
            .build();

        reviewMapper.createReview(response);
    }

    @Override
    @Notify(type = NotificationType.REVIEW_UPDATE)
    public void updateReview(Long userId, Long reviewId, UpdateReviewRequestDto updateReviewRequestDto, HttpServletRequest request) {

        User user = userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("존재하는 유저가 없습니다.", ErrorCode.UNAUTHORIZED));

        String ip = jwtTokenProvider.getIpFromRequest(request);

        securityService.accessDeniedBlackUser(userId, ip);

        reviewValidator.validateReviewContent(updateReviewRequestDto.getContent(), userId, ip);

        Review review = reviewMapper.findById(reviewId)
                .orElseThrow(() -> new CustomException("존재하지 않는 리뷰입니다.", ErrorCode.BAD_REQUEST));

        if (!review.getUserId().equals(userId)) {
            String reason = "리뷰 수정 권한 없음 - 타인 리뷰";
            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), ip, reason
            );
            log.warn(securityWarning);

            securityService.recordFailedAccess(userId, ip, reason);
            throw new CustomException("본인의 리뷰만 수정할 수 있습니다.", ErrorCode.ACCESS_DENIED);
        }

        review.updateReview(updateReviewRequestDto.getContent(), updateReviewRequestDto.getCodeLine());
        reviewMapper.updateReview(review);
    }

    @Override
    public void deleteReview(Long userId, Long reviewId, HttpServletRequest request) {
        Review review = reviewMapper.findById(reviewId)
                .orElseThrow(() -> new CustomException("존재하지 않는 리뷰입니다.", ErrorCode.BAD_REQUEST));

        User user = userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("존재하는 유저가 없습니다.", ErrorCode.UNAUTHORIZED));

        String ip = jwtTokenProvider.getIpFromRequest(request);
        securityService.accessDeniedBlackUser(userId, ip);

        if (!review.getUserId().equals(userId)) {
            String reason = "회원 리뷰 삭제 비정상 접근";

            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), ip, reason
            );
            log.warn(securityWarning);

            // [추가] 잘못된 접근 기록
            securityService.recordFailedAccess(userId, ip, reason);
            throw new CustomException("본인의 리뷰만 삭제할 수 있습니다.", ErrorCode.ACCESS_DENIED);
        }

        reviewMapper.deleteReview(reviewId);
    }

    @Override
    @Notify(type = NotificationType.REVIEW_LIKE)
    public LikeReviewResponseDto likeReview(Long userId, Long reviewId) {
        Review review = reviewMapper.findById(reviewId)
                .orElseThrow(() -> new CustomException("존재하는 리뷰가 없습니다.", ErrorCode.BAD_REQUEST));

        userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("존재하는 유저가 없습니다.", ErrorCode.BAD_REQUEST));

        boolean isExistsUserReactionInReview = reviewMapper.existsReviewLikeUser(userId, reviewId);

        boolean isLike;
        if (isExistsUserReactionInReview) {
            reviewMapper.deleteReviewReaction(userId, reviewId);
            reviewMapper.decreaseLikeCount(reviewId);
            isLike = false; // false날라가면 이미 좋아요가 눌린 상태이므로 좋아요 취소로 판단
        } else {
            reviewMapper.insertReviewReaction(userId, reviewId);
            reviewMapper.increaseLikeCount(reviewId);
            isLike = true;
        }
        return LikeReviewResponseDto.builder()
                .review(review)
                .isLike(isLike)
                .build();
    }

    @Override
    public ReviewMatchResponseDto getReviewMatches(Long userId, Long campaignProblemId) {
        User user = userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("존재하지 않는 회원입니다.", ErrorCode.USER_NOT_FOUND));

        if (!campaignProblemMapper.existsCampaignProblem(campaignProblemId)) {
            throw new CustomException("존재하지 않는 캠페인 문제입니다.", ErrorCode.CAMPAIGN_PROBLEM_NOT_FOUND);
        }

        // 내 review, userinfo 찾기
        Submission submission = submissionMapper.findSubmissionByUserIdAndCampaignProblemId(userId, campaignProblemId);
        List<Algorithm> usedAlgorithmList = algorithmMapper.findAllBySubmissionId(submission.getId());

        ReviewMatchDetailResponseDto myReviewInfo = ReviewMatchDetailResponseDto.from(null,
                SubmissionDetailResponseDto.from(submission, usedAlgorithmList),
                UserInfoResponseDto.from(user));

        // reviewer 리스트 찾기
        List<ReviewMatchDetailResponseDto> reviewerList = submissionMapper.findReviewMatchDetailByTargetSubmissionId(
                submission.getId());

        // reviewee 리스트 찾기
        List<ReviewMatchDetailResponseDto> revieweeList = submissionMapper.findReviewTargets(userId,
                campaignProblemId);

        return new ReviewMatchResponseDto(reviewerList, revieweeList, myReviewInfo);
    }

    @Override
    public PageResponseDto<RequireReviewResponseDto> getRequireReviews(Long userId, PageRequestDto pageRequestDto) {
        List<RequireReviewResponseDto> requireReviews = reviewMapper.getRequireReviews(userId, pageRequestDto);

        long totalCount = reviewMapper.countMyRequireReviews(userId);
        PageInfo pageInfo = new PageInfo(pageRequestDto.getOffset() / pageRequestDto.getLimit(),
                pageRequestDto.getLimit(), totalCount);
        SortInfo sortInfo = new SortInfo(pageRequestDto.getSortBy(),
                pageRequestDto.getSortDirection());

        return new PageResponseDto<>(requireReviews, pageInfo, sortInfo);
    }

    @Override
    public PageResponseDto<MyReviewResponseDto> getMyReceiveReviews(Long userid, PageRequestDto pageRequestDto) {
        List<MyReviewResponseDto> receiveReviews = reviewMapper.findReceivedReviews(userid,
                pageRequestDto);

        long totalCount = reviewMapper.countReceivedReviews(userid);
        PageInfo pageInfo = new PageInfo(pageRequestDto.getOffset() / pageRequestDto.getLimit(),
                pageRequestDto.getLimit(), totalCount);
        SortInfo sortInfo = new SortInfo(pageRequestDto.getSortBy(),
                pageRequestDto.getSortDirection());

        return new PageResponseDto<>(receiveReviews, pageInfo, sortInfo);
    }

    @Override
    public PageResponseDto<MyReviewResponseDto> getMyWrittenReviews(Long userId,
                                                                    PageRequestDto pageRequestDto) {
        List<MyReviewResponseDto> writtenReviews = reviewMapper.findWrittenReviews(userId,
                pageRequestDto);

        long totalCount = reviewMapper.countWrittenReviews(userId);
        PageInfo pageInfo = new PageInfo(pageRequestDto.getOffset() / pageRequestDto.getLimit(),
                pageRequestDto.getLimit(), totalCount);
        SortInfo sortInfo = new SortInfo(pageRequestDto.getSortBy(),
                pageRequestDto.getSortDirection());
        return new PageResponseDto<>(writtenReviews, pageInfo, sortInfo);
    }


}
