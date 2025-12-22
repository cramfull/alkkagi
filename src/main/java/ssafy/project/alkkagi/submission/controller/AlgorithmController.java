package ssafy.project.alkkagi.submission.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ssafy.project.alkkagi.commons.dto.SuccessResponse;
import ssafy.project.alkkagi.submission.dto.response.AlgorithmSearchListResponse;
import ssafy.project.alkkagi.submission.service.AlgorithmService;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/submissions/algorithm")
public class AlgorithmController {

    private final AlgorithmService algorithmService;

    @GetMapping
    public SuccessResponse getAlgorithm(@RequestParam String keyword) {
        return new SuccessResponse("알고리즘 조회를 성공행했습니다.", new AlgorithmSearchListResponse(algorithmService.getAlgorithm(keyword)));
    }
}
