package ssafy.project.alkkagi.problem.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ssafy.project.alkkagi.problem.entity.Problem;
import ssafy.project.alkkagi.problem.repository.ProblemMapper;
import ssafy.project.alkkagi.problem.service.ProblemService;

@Service
@RequiredArgsConstructor
public class ProblemServiceImpl implements ProblemService {

    private final ProblemMapper problemMapper;

    @Override
    public Problem getProblem(Long campaignProblemId) {
        return problemMapper.getProblem(campaignProblemId);
    }
}
