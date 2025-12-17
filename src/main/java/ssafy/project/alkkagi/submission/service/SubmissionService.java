package ssafy.project.alkkagi.submission.service;

import ssafy.project.alkkagi.submission.dto.request.CreateCodeSubmissionDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionDetailResponseDto;

public interface SubmissionService {

    void createCodeSubmission(Long userId, Long campaignProblemId, CreateCodeSubmissionDto createCodeSubmissionDto);

    SubmissionDetailResponseDto getDetailSubmissionInfo(Long submissionId);
}
