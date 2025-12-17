package ssafy.project.alkkagi.submission.repository;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.submission.entity.Algorithm;

// R
@Mapper
public interface AlgorithmMapper {

    List<Algorithm> getAlgorithm(@Param("names")List<String> names);

    List<Algorithm> findAllBySubmissionId(Long submissionId);
}
