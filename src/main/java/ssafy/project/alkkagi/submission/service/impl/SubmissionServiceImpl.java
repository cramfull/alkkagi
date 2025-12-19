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

        // 유효성 검사 음 ㅇ믕므 ㅇ믕ㅁ팻쓰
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

        List<String> inputNames = dto.getAlgorithmList();  // ["수학", "구현"]

        if(inputNames != null && !inputNames.isEmpty()) {

            // 이름 리스트로 DB에 있는 알고리즘 객체들을 조회  [{id:1, name:BFS}, {id:5, name:DP}]
            List<Algorithm> foundAlgorithms = algorithmMapper.getAlgorithm(inputNames);

            if(!foundAlgorithms.isEmpty()) {
                List<Long> algorithmIds = foundAlgorithms.stream()
                        .map(Algorithm::getId)
                        .collect(Collectors.toUnmodifiableList());

                submissionMapper.insertSubmissionAlgorithms(submission.getId(), algorithmIds);
            }
        }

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
