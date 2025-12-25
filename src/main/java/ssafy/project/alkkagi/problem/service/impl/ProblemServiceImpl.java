package ssafy.project.alkkagi.problem.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ssafy.project.alkkagi.problem.dto.response.ProblemResponseListDto;
import ssafy.project.alkkagi.problem.entity.PlatformType;
import ssafy.project.alkkagi.problem.entity.Problem;
import ssafy.project.alkkagi.problem.repository.ProblemMapper;
import ssafy.project.alkkagi.problem.service.ProblemService;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProblemServiceImpl implements ProblemService {

    private final ProblemMapper problemMapper;

    @Override
    public ProblemResponseListDto searchProblem(Long userId, String platformType, String keyword) {
        log.info("platformType : {}", PlatformType.fromString(platformType));
        log.info("keyword : {}", keyword.trim().replaceAll(" ", ""));
        return new ProblemResponseListDto(
            problemMapper.searchProblems(
                PlatformType.fromString(platformType).name(),
                keyword.trim().replaceAll(" ", "")
            )
        );
    }

    @Override
    public Problem getProblem(Long campaignProblemId) {
        return problemMapper.getProblem(campaignProblemId);
    }

    @Override
    public List<Problem> getTodayProblems() {
        return problemMapper.getTodayProblems();
    }
}
