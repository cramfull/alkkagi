package ssafy.project.alkkagi.submission.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ssafy.project.alkkagi.commons.constant.Constant;
import ssafy.project.alkkagi.commons.dto.PageInfo;
import ssafy.project.alkkagi.commons.dto.PageRequestDto;
import ssafy.project.alkkagi.commons.dto.PageResponseDto;
import ssafy.project.alkkagi.commons.dto.SortInfo;
import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;
import ssafy.project.alkkagi.commons.utils.S3Service;
import ssafy.project.alkkagi.submission.dto.request.CreateCodeSubmissionDto;
import ssafy.project.alkkagi.submission.dto.response.MySubmissionResponseDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionDetailResponseDto;
import ssafy.project.alkkagi.submission.dto.response.UserSubmissionResponseDto;
import ssafy.project.alkkagi.submission.entity.Algorithm;
import ssafy.project.alkkagi.submission.entity.Submission;
import ssafy.project.alkkagi.submission.repository.AlgorithmMapper;
import ssafy.project.alkkagi.submission.repository.SubmissionMapper;
import ssafy.project.alkkagi.submission.service.SubmissionService;
import ssafy.project.alkkagi.user.entity.User;
import ssafy.project.alkkagi.user.repository.UserMapper;
import ssafy.project.alkkagi.user.service.impl.SecurityService;
import ssafy.project.alkkagi.user.service.jwt.JwtTokenProvider;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionMapper submissionMapper;
    private final S3Service s3Service;
    private final AlgorithmMapper algorithmMapper;
    private final UserMapper userMapper;
    private final CodeSubmissionValidator codeSubmissionValidator;
    private final JwtTokenProvider jwtTokenProvider;
    private final SecurityService securityService;

    @Override
    public void createCodeSubmission(Long userId, Long campaignProblemId, CreateCodeSubmissionDto dto, HttpServletRequest request) {

        User user = userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("존재하는 유저가 없습니다.", ErrorCode.UNAUTHORIZED));

        String ip = jwtTokenProvider.getIpFromRequest(request);

        // 블랙리스트 체크
        securityService.accessDeniedBlackUser(userId, ip);

        // 코드 유효성 검증
        codeSubmissionValidator.validateCodeSubmission(dto.getCode(), dto.getLanguage(), userId, ip);

        boolean isFirstTimeUser = !submissionMapper.existsByUserIdAndCampaignProblemId(userId, campaignProblemId);

        boolean isFirstSuccess = dto.getIsSuccess() && !submissionMapper.existsSuccessByUserIdAndCampaignProblemId(userId, campaignProblemId);

        // S3 업로드 및 제출 데이터 저장
        String codeUrl = s3Service.uploadText(userId, dto.getCode());

        Submission submission = Submission.builder()
                .userId(userId)
                .campaignProblemId(campaignProblemId)
                .language(dto.getLanguage())
                .code(codeUrl)
                .strategy(dto.getStrategy())
                .isSuccess(dto.getIsSuccess())
                .execTime(dto.getExecTime())
                .memory(dto.getMemory())
                .viewCount(Constant.DEFAULT_VIEWCOUNT_VALUE)
                .createdAt(LocalDateTime.now())
                .modifiedAt(LocalDateTime.now())
                .build();

        submissionMapper.createSubmission(submission);

        // 알고리즘 리스트 저장
        List<String> inputNames = dto.getAlgorithmList();
        if(inputNames != null && !inputNames.isEmpty()) {
            List<Algorithm> foundAlgorithms = algorithmMapper.getAlgorithm(inputNames);
            if(!foundAlgorithms.isEmpty()) {
                List<Long> algorithmIds = foundAlgorithms.stream()
                        .map(Algorithm::getId)
                        .collect(Collectors.toUnmodifiableList());
                submissionMapper.insertSubmissionAlgorithms(submission.getId(), algorithmIds);
            }
        }

        // 카운트 업데이트
        submissionMapper.updateCampaignProblemCounters(
                dto.getIsSuccess(),
                userId,
                campaignProblemId,
                true,
                isFirstTimeUser,
                isFirstSuccess
        );
    }

    @Override
    public SubmissionDetailResponseDto getDetailSubmissionInfo(Long submissionId) {
        Submission submission = submissionMapper.findById(submissionId)
                .orElseThrow(() -> new CustomException("존재하는 제출이 없습니다.", ErrorCode.BAD_REQUEST));

        List<Algorithm> usedAlgorithmList = algorithmMapper.findAllBySubmissionId(submissionId);

        return SubmissionDetailResponseDto.from(submission, usedAlgorithmList);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<MySubmissionResponseDto> getAllCodeSubmissionByMe(
            Long userId, PageRequestDto pageRequestDto) {
        User user = userMapper.findById(userId)
            .orElseThrow(() -> new CustomException("존재하지 않는 회원입니다.",
                ErrorCode.USER_NOT_FOUND));

        List<MySubmissionResponseDto> mySubmissionResponseDtoList = submissionMapper.selectMySubmissions(
            userId, pageRequestDto);

        long totalCount = submissionMapper.countMySubmissions(userId);
        PageInfo pageInfo = new PageInfo(pageRequestDto.getOffset() / pageRequestDto.getLimit(),
            pageRequestDto.getLimit(), totalCount);
        SortInfo sortInfo = new SortInfo(pageRequestDto.getSortBy(),
            pageRequestDto.getSortDirection());

        return new PageResponseDto<>(mySubmissionResponseDtoList, pageInfo, sortInfo);
    }

    @Override
    public PageResponseDto<UserSubmissionResponseDto> getAllSubmissionsByCampaignProblem(
        Long userId, Long campaignProblemId, PageRequestDto pageRequestDto) {
        User user = userMapper.findById(userId)
            .orElseThrow(() -> new CustomException("존재하지 않는 회원입니다.",
                ErrorCode.USER_NOT_FOUND));

        List<UserSubmissionResponseDto> userSubmissionResponseDtoList = submissionMapper.findAllByCampaignProblemId(
            campaignProblemId, pageRequestDto);

        long totalCount = submissionMapper.countByCampaignProblemId(campaignProblemId);

        PageInfo pageInfo = new PageInfo(pageRequestDto.getOffset() / pageRequestDto.getLimit(),
            pageRequestDto.getLimit(), totalCount);
        SortInfo sortInfo = new SortInfo(pageRequestDto.getSortBy(),
            pageRequestDto.getSortDirection());

        return new PageResponseDto<>(userSubmissionResponseDtoList, pageInfo, sortInfo);
    }

    @Override
    public SubmissionDetailResponseDto getLatestSubmission(Long userId, Long campaignProblemId) {
        Submission submission = submissionMapper.findLatestByCampaignProblemId(userId, campaignProblemId)
            .orElseThrow(() -> new CustomException("존재하는 제출이 없습니다.", ErrorCode.BAD_REQUEST));

        List<Algorithm> usedAlgorithmList = algorithmMapper.findAllBySubmissionId(submission.getId());

        return SubmissionDetailResponseDto.from(submission, usedAlgorithmList);    }
}
