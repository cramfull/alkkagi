package ssafy.project.alkkagi.problem.repository;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.problem.entity.PlatformType;
import ssafy.project.alkkagi.problem.entity.Problem;

// R
@Mapper
public interface ProblemMapper {

    List<Problem> searchProblems(@Param("platformType") String platformType, @Param("keyword") String keyword);

    Problem getProblem(Long campaignProblemId);

    List<Problem> getTodayProblems();
}
