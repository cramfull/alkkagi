package ssafy.project.alkkagi.problem.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ssafy.project.alkkagi.commons.dto.SuccessResponse;
import ssafy.project.alkkagi.problem.service.ProblemService;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/problems")
public class ProblemController {

    private final ProblemService problemService;

    @GetMapping("/{campaignProblemId}")
    public ResponseEntity<SuccessResponse> getProblem(@PathVariable Long campaignProblemId) {
        return ResponseEntity.ok(
            SuccessResponse
                .success("Problem 조회 성공", problemService.getProblem(campaignProblemId)));
    }

}
