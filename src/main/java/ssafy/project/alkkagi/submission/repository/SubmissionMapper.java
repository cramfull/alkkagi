package ssafy.project.alkkagi.submission.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.commons.dto.PageRequestDto;
import ssafy.project.alkkagi.review.dto.response.ReviewMatchDetailResponseDto;
import ssafy.project.alkkagi.submission.dto.SubmissionProblemQueryDto;
import ssafy.project.alkkagi.submission.dto.response.MySubmissionResponseDto;
import ssafy.project.alkkagi.submission.dto.response.SubmissionListResponseDto;
import ssafy.project.alkkagi.submission.dto.response.UserSubmissionResponseDto;
import ssafy.project.alkkagi.submission.entity.Submission;

import java.util.List;
import java.util.Optional;

// C R D
@Mapper
public interface SubmissionMapper {

    void createSubmission(Submission submission);

    void insertSubmissionAlgorithms(@Param("submissionId") Long submissionId,
        @Param("algorithmIds") List<Long> algorithmIds);

    Optional<Submission> findById(Long submissionId);

    Optional<Submission> findLatestByCampaignProblemId(Long userId, Long campaignProblemId);

    List<MySubmissionResponseDto> selectMySubmissions(
        @Param("userId") Long userId,
        @Param("pageDto") PageRequestDto pageDto
    );

    // 개수 조회
    long countMySubmissions(
        @Param("userId") Long userId
    );

    boolean existsByUserIdAndCampaignProblemId(@Param("userId") Long userId,
        @Param("campaignProblemId") Long campaignProblemId);

    /**
     * 2. 이전에 한 번이라도 정답(true)을 맞춘 적이 있는지 확인 (해결사 수 체크용)
     */
    boolean existsSuccessByUserIdAndCampaignProblemId(@Param("userId") Long userId,
        @Param("campaignProblemId") Long campaignProblemId);

    /**
     * 3. 캠페인 문제의 카운트들을 업데이트
     */
    void updateCampaignProblemCounters(
        @Param("isSuccess") Boolean isSuccess,
        @Param("userId") Long userId,
        @Param("id") Long campaignProblemId,
        @Param("incSubmission") boolean incSubmission, // 무조건 true 전달 예정
        @Param("incParticipant") boolean incParticipant, // 첫 제출일 때만 true
        @Param("incSolved") boolean incSolved           // 첫 정답일 때만 true
    );

    List<Submission> findAllLatestByCampaignProblemId(Long campaignId);

    List<SubmissionProblemQueryDto> findAllLatestWithProblemByCampaignProblemId(Long campaignId);

    Submission findSubmissionByUserIdAndCampaignProblemId(Long userId, Long campaignProblemId);

    List<ReviewMatchDetailResponseDto> findReviewMatchDetailByTargetSubmissionId(Long submissionId);

    List<ReviewMatchDetailResponseDto> findReviewTargets(
        @Param("userId") Long userId,
        @Param("campaignProblemId") Long campaignProblemId
    );

    List<UserSubmissionResponseDto> findAllByCampaignProblemId(
        @Param("campaignProblemId") Long campaignProblemId, @Param("pageDto") PageRequestDto pageDto
    );

    long countByCampaignProblemId(@Param("campaignProblemId") Long campaignProblemId);
}
