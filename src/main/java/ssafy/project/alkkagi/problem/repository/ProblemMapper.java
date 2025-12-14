package ssafy.project.alkkagi.problem.repository;

import org.apache.ibatis.annotations.Mapper;
import ssafy.project.alkkagi.problem.entity.Problem;

// R
@Mapper
public interface ProblemMapper {

    Problem getProblem(Long campaignProblemId);
}
