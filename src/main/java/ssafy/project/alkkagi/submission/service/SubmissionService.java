package ssafy.project.alkkagi.submission.service;

import ssafy.project.alkkagi.commons.dto.PageRequestDto;
import ssafy.project.alkkagi.commons.dto.PageResponseDto;
import ssafy.project.alkkagi.submission.dto.request.CreateCodeSubmissionDto;
import ssafy.project.alkkagi.submission.dto.response.MySubmissionResponseDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionDetailResponseDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionListResponseDto;

public interface SubmissionService {

    void createCodeSubmission(Long userId, Long campaignProblemId, CreateCodeSubmissionDto createCodeSubmissionDto);

    SubmissionDetailResponseDto getDetailSubmissionInfo(Long submissionId);

    PageResponseDto<MySubmissionResponseDto> getAllCodeSubmissionByMe(Long userId, PageRequestDto pageRequestDto);
}
