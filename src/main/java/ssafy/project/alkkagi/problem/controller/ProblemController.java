package ssafy.project.alkkagi.problem.controller;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ssafy.project.alkkagi.commons.dto.SuccessResponse;
import ssafy.project.alkkagi.problem.service.ProblemService;
import ssafy.project.alkkagi.user.service.security.CustomUserDetails;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/problems")
public class ProblemController {

    private final ProblemService problemService;

    @GetMapping
    public SuccessResponse searchProblems(
        @AuthenticationPrincipal CustomUserDetails customUserDetails,
        @RequestParam(value = "platform-type") String platformType,
        @RequestParam(value = "keyword", required = false) String keyword
    ) {
        return SuccessResponse
            .success("Problem 검색 성공",
                problemService.searchProblem(customUserDetails.getUserId(), platformType, keyword));
    }

    @GetMapping("/{campaignProblemId}")
    public SuccessResponse getProblem(@PathVariable Long campaignProblemId) {
        return SuccessResponse
            .success("Problem 조회 성공", problemService.getProblem(campaignProblemId));
    }

    @GetMapping("/today")
    public SuccessResponse getTodayProblems() {
        return SuccessResponse
            .success("오늘의 문제 조회 성공", Map.of("problems", problemService.getTodayProblems()));
    }

}
