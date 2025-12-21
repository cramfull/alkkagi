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
import ssafy.project.alkkagi.submission.dto.response.MySubmissionResponseDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionDetailResponseDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionListResponseDto;
import ssafy.project.alkkagi.submission.entity.Algorithm;
import ssafy.project.alkkagi.submission.entity.Submission;
import ssafy.project.alkkagi.submission.repository.AlgorithmMapper;
import ssafy.project.alkkagi.submission.repository.SubmissionMapper;
import ssafy.project.alkkagi.submission.service.SubmissionService;
import ssafy.project.alkkagi.user.entity.User;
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
    private final UserMapper userMapper;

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
}
