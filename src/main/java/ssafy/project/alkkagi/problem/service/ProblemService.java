package ssafy.project.alkkagi.problem.service;

import java.util.List;
import ssafy.project.alkkagi.problem.dto.response.ProblemResponseListDto;
import ssafy.project.alkkagi.problem.entity.Problem;

public interface ProblemService {

    ProblemResponseListDto searchProblem(Long userId, String platformType, String keyword);

    Problem getProblem(Long programProblemId);

    List<Problem> getTodayProblems();
}
