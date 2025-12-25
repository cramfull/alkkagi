package ssafy.project.alkkagi.submission.service;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import ssafy.project.alkkagi.commons.dto.PageRequestDto;
import ssafy.project.alkkagi.commons.dto.PageResponseDto;
import ssafy.project.alkkagi.submission.dto.request.CreateCodeSubmissionDto;
import ssafy.project.alkkagi.submission.dto.response.MySubmissionResponseDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionDetailResponseDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionListResponseDto;
import ssafy.project.alkkagi.submission.dto.response.UserSubmissionResponseDto;
import ssafy.project.alkkagi.submission.entity.Submission;

public interface SubmissionService {

    void createCodeSubmission(Long userId, Long campaignProblemId, CreateCodeSubmissionDto createCodeSubmissionDto, HttpServletRequest request);

    SubmissionDetailResponseDto getDetailSubmissionInfo(Long submissionId);

    PageResponseDto<MySubmissionResponseDto> getAllCodeSubmissionByMe(Long userId, PageRequestDto pageRequestDto);

    PageResponseDto<UserSubmissionResponseDto> getAllSubmissionsByCampaignProblem(Long userId,
        Long campaignProblemId, PageRequestDto pageRequestDto);

    SubmissionDetailResponseDto getLatestSubmission(Long userId, Long campaignProblemId);
}
