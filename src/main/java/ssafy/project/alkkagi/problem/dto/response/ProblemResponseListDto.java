package ssafy.project.alkkagi.problem.dto.response;

import java.util.List;
import ssafy.project.alkkagi.problem.entity.Problem;

public record ProblemResponseListDto (
    List<Problem> searchedProblems
){
}
