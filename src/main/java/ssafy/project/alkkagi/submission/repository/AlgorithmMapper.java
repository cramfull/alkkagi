package ssafy.project.alkkagi.submission.repository;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.submission.dto.SubmissionAlgorithmFlatDto;
import ssafy.project.alkkagi.submission.entity.Algorithm;
import ssafy.project.alkkagi.submission.entity.Submission;

// R
@Mapper
public interface AlgorithmMapper {

    List<Algorithm> getAlgorithm(@Param("names")List<String> names);

    List<Algorithm> findAllBySubmissionId(Long campaignProblemId);

    List<SubmissionAlgorithmFlatDto> findAllAlgorithmsByCampaignId(Long campaignId);
}
