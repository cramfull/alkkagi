package ssafy.project.alkkagi.submission.service.impl;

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
import ssafy.project.alkkagi.commons.utils.S3Service;
import ssafy.project.alkkagi.submission.dto.request.CreateCodeSubmissionDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionDetailResponseDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionListResponseDto;
import ssafy.project.alkkagi.submission.entity.Algorithm;
import ssafy.project.alkkagi.submission.entity.Submission;
import ssafy.project.alkkagi.submission.repository.AlgorithmMapper;
import ssafy.project.alkkagi.submission.repository.SubmissionMapper;
import ssafy.project.alkkagi.submission.service.SubmissionService;
import ssafy.project.alkkagi.user.repository.UserMapper;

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

    @Override
    public void createCodeSubmission(Long userId, Long campaignProblemId, CreateCodeSubmissionDto dto) {

        // [Step 1] 상태 확인 (제출 기록을 넣기 전에 수행해야 '이번 제출'이 포함되지 않음)

        // 1. 참여자 수 증가 여부: 이 유저가 이 문제에 대해 제출한 기록이 아예 없는가?
        boolean isFirstTimeUser = !submissionMapper.existsByUserIdAndCampaignProblemId(userId, campaignProblemId);

        // 2. 정답자 수 증가 여부:
        //    - 이번 제출이 정답(true)이고,
        //    - 기존에 이 유저가 이 문제를 맞춘 기록이 없는가?
        boolean isFirstSuccess = dto.getIsSuccess() && !submissionMapper.existsSuccessByUserIdAndCampaignProblemId(userId, campaignProblemId);

        // [Step 2] S3 업로드 및 제출 데이터 저장 (기존 로직)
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

        // [Step 3] 알고리즘 리스트 저장 (기존 로직)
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

        // [Step 4] 카운트 업데이트 실행
        submissionMapper.updateCampaignProblemCounters(
                dto.getIsSuccess(),
                userId,
                campaignProblemId,
                true,             // submissionCount는 제출할 때마다 무조건 증가
                isFirstTimeUser,  // 이 유저가 생전 처음 이 문제에 발을 들였다면 참여자 수 +1
                isFirstSuccess    // 이 유저가 처음으로 정답을 맞췄다면 성공자 수 +1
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
    public PageResponseDto<SubmissionListResponseDto> getAllCodeSubmissionByMe(
            Long userId, PageRequestDto pageDto) {

        // 1. 정렬 컬럼 안전하게 변환 (CamelCase -> SnakeCase)
        // SQL Injection 방지 및 매핑
        String dbSortBy = "s.created_at"; // 기본값
        if ("viewCount".equals(pageDto.getSortBy())) dbSortBy = "s.view_count";
        else if ("id".equals(pageDto.getSortBy())) dbSortBy = "s.id";

        // 2. DB에서 데이터 목록 조회 (Content)
        List<SubmissionListResponseDto> content = submissionMapper.findAllByMe(
                userId,
                dbSortBy,
                pageDto.getSortDirection(),
                pageDto.getLimit(),
                pageDto.getOffset()
        );

        // 3. DB에서 전체 개수 조회 (Total Count)
        long totalCount = submissionMapper.countAllByMe(userId);

        // 4. PageInfo 생성 (계산 로직)
        // PageInfo 구조를 몰라서 일반적인 필드로 가정했습니다. 생성자에 맞춰 수정해주세요.
        // 보통: (현재페이지, 페이지크기, 전체개수, 전체페이지수)
        int currentPage = (pageDto.getOffset() / pageDto.getLimit()) + 1;
        int totalPages = (int) Math.ceil((double) totalCount / pageDto.getLimit());

        PageInfo pageInfo = new PageInfo(currentPage, pageDto.getLimit(), totalCount, totalPages);

        // 5. SortInfo 생성
        SortInfo sortInfo = new SortInfo(pageDto.getSortBy(), pageDto.getSortDirection());

        // 6. 최종 DTO 반환
        return PageResponseDto.of(content, pageInfo, sortInfo);
    }

}
