package ssafy.project.alkkagi.submission.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.submission.entity.Submission;

import java.util.List;
import java.util.Optional;

// C R D
@Mapper
public interface SubmissionMapper {

    void createSubmission(Submission submission);

    void insertSubmissionAlgorithms(@Param("submissionId") Long submissionId, @Param("algorithmIds") List<Long> algorithmIds);

    Optional<Submission> findById(Long submissionId);
}
