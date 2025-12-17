package ssafy.project.alkkagi.submission.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ssafy.project.alkkagi.commons.dto.SuccessResponse;
import ssafy.project.alkkagi.submission.dto.request.CreateCodeSubmissionDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionDetailResponseDto;
import ssafy.project.alkkagi.submission.entity.Submission;
import ssafy.project.alkkagi.submission.service.SubmissionService;
import ssafy.project.alkkagi.user.service.security.CustomUserDetails;

@RestController
@RequestMapping("/api/v1/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping("/{campaignProblemId}")
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse submitCode(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @PathVariable("campaignProblemId") Long campaignProblemId,
            @RequestBody CreateCodeSubmissionDto createCodeSubmissionDto
    ) {
        Long userId = customUserDetails.getUserId();
        submissionService.createCodeSubmission(userId, campaignProblemId, createCodeSubmissionDto);
        return SuccessResponse.success("코드 제출을 성공했습니다.", null);
    }

    @GetMapping("/{submissionId}")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse getDetailCodeSubmission(
            @PathVariable("submissionId") Long submissionId
    ) {
        SubmissionDetailResponseDto submissionDetailResponseDto = submissionService.getDetailSubmissionInfo(submissionId);
        return SuccessResponse.success("코드 제출 정보 상세 조회 성공", submissionDetailResponseDto);
    }

    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse getAllCodeSubmissionByMe(
            @AuthenticationPrincipal CustomUserDetails customUserDetails
    ) {

        return SuccessResponse.success("내가 푼 문제 조회 성공", null);
    }
}
