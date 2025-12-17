package ssafy.project.alkkagi.submission.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ssafy.project.alkkagi.campaign.repository.CampaignMapper;
import ssafy.project.alkkagi.campaign.repository.CampaignProblemMapper;
import ssafy.project.alkkagi.commons.constant.Constant;
import ssafy.project.alkkagi.commons.utils.S3Service;
import ssafy.project.alkkagi.submission.dto.request.CreateCodeSubmissionDto;
import ssafy.project.alkkagi.submission.entity.Algorithm;
import ssafy.project.alkkagi.submission.entity.Submission;
import ssafy.project.alkkagi.submission.repository.AlgorithmMapper;
import ssafy.project.alkkagi.submission.repository.SubmissionAlgorithmMapper;
import ssafy.project.alkkagi.submission.repository.SubmissionMapper;
import ssafy.project.alkkagi.submission.service.SubmissionService;
import ssafy.project.alkkagi.user.repository.UserMapper;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionMapper submissionMapper;
    private final CampaignProblemMapper campaignProblemMapper;
    private final UserMapper userMapper;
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

}
