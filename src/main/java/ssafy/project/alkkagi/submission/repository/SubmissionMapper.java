package ssafy.project.alkkagi.submission.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.review.dto.response.ReviewMatchDetailResponseDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionListResponseDto;
import ssafy.project.alkkagi.submission.entity.Submission;

import java.util.List;
import java.util.Optional;

// C R D
@Mapper
public interface SubmissionMapper {

    void createSubmission(Submission submission);

    void insertSubmissionAlgorithms(@Param("submissionId") Long submissionId, @Param("algorithmIds") List<Long> algorithmIds);

    Optional<Submission> findById(Long submissionId);

    List<SubmissionListResponseDto> findAllByMe(
            @Param("userId") Long userId,
            @Param("sortBy") String sortBy,
            @Param("sortDirection") String sortDirection,
            @Param("limit") Integer limit,
            @Param("offset") Integer offset
    );

    // 개수 조회
    long countAllByMe(
            @Param("userId") Long userId
    );

    List<Submission> findAllLatestByCampaignProblemId(Long campaignId);

    Submission findSubmissionByUserIdAndCampaignProblemId(Long userId, Long campaignProblemId);

    List<ReviewMatchDetailResponseDto> findReviewMatchDetailByTargetSubmissionId(Long submissionId);

    List<ReviewMatchDetailResponseDto> findReviewTargets(
        @Param("userId") Long userId,
        @Param("campaignProblemId") Long campaignProblemId
    );
}
