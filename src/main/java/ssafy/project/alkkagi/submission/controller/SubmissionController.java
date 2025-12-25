package ssafy.project.alkkagi.submission.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ssafy.project.alkkagi.commons.dto.*;
import ssafy.project.alkkagi.submission.dto.request.CreateCodeSubmissionDto;
import ssafy.project.alkkagi.submission.dto.response.MySubmissionResponseDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionDetailResponseDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionListResponseDto;
import ssafy.project.alkkagi.submission.dto.response.UserSubmissionResponseDto;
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
            @RequestBody CreateCodeSubmissionDto createCodeSubmissionDto,
            HttpServletRequest request
    ) {
        Long userId = customUserDetails.getUserId();
        submissionService.createCodeSubmission(userId, campaignProblemId, createCodeSubmissionDto, request);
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

    @GetMapping("/{campaignProblemId}/latest")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse getDetailCodeLatestSubmission(
        @AuthenticationPrincipal CustomUserDetails customUserDetails,
        @PathVariable("campaignProblemId") Long campaignProblemId
    ) {
        SubmissionDetailResponseDto submissionDetailResponseDto = submissionService.getLatestSubmission(
            customUserDetails.getUserId(), campaignProblemId);
        return SuccessResponse.success("코드 최신 제출 정보 상세 조회 성공", submissionDetailResponseDto);
    }

    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public SuccessResponse getAllCodeSubmissionByMe(
            @AuthenticationPrincipal CustomUserDetails customUserDetails,
            @RequestParam(value = "sortBy", defaultValue = "createdAt") String sortBy,
            @RequestParam(value = "sortDirection", defaultValue = "desc") String sortDirection,
            @RequestParam(value = "limit", defaultValue = "10") Integer limit,
            @RequestParam(value = "offset", defaultValue = "0") Integer offset
    ) {
        // 1. 요청 DTO 빌드
        PageRequestDto pageRequestDto = PageRequestDto.builder()
                .limit(limit)
                .offset(offset)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();

        // 2. 서비스 호출 (리턴 타입이 이미 PageResponseDto임)
        PageResponseDto<MySubmissionResponseDto> mySubmissionList =
                submissionService.getAllCodeSubmissionByMe(
                        customUserDetails.getUserId(),
                        pageRequestDto
                );

        // 3. 응답
        return SuccessResponse.success("내가 푼 문제 조회 성공", mySubmissionList);
    }

    @GetMapping("/{campaignProblemId}/lists")
    public SuccessResponse getCampaignProblemSubmissions(
        @AuthenticationPrincipal CustomUserDetails customUserDetails,
        @PathVariable Long campaignProblemId,
        @RequestParam(value = "sortBy", defaultValue = "createdAt") String sortBy,
        @RequestParam(value = "sortDirection", defaultValue = "desc") String sortDirection,
        @RequestParam(value = "limit", defaultValue = "10") Integer limit,
        @RequestParam(value = "offset", defaultValue = "0") Integer offset
    ){
        PageRequestDto pageRequestDto = PageRequestDto.builder()
            .limit(limit)
            .offset(offset)
            .sortBy(sortBy)
            .sortDirection(sortDirection)
            .build();

        PageResponseDto<UserSubmissionResponseDto> submissionList = submissionService.getAllSubmissionsByCampaignProblem(
            customUserDetails.getUserId(),
            campaignProblemId, pageRequestDto);

        return SuccessResponse.success("제출 리스트 조회 성공!", submissionList);
    }
}
