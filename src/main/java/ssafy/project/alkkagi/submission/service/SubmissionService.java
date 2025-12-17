package ssafy.project.alkkagi.submission.service;

import ssafy.project.alkkagi.submission.dto.request.CreateCodeSubmissionDto;

public interface SubmissionService {

    void createCodeSubmission(Long userId, Long campaignProblemId, CreateCodeSubmissionDto createCodeSubmissionDto);

}
