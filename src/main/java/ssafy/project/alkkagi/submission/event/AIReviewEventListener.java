package ssafy.project.alkkagi.submission.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ssafy.project.alkkagi.ai.service.OpenAIService;
import ssafy.project.alkkagi.problem.entity.Problem;
import ssafy.project.alkkagi.review.dto.request.CreateReviewRequestDto;
import ssafy.project.alkkagi.review.service.ReviewService;
import ssafy.project.alkkagi.submission.entity.Submission;

@Slf4j
@Component
@RequiredArgsConstructor
public class AIReviewEventListener {

    private final OpenAIService openAIService;
    private final ReviewService reviewService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleSubmissionAiReview(SubmissionAIReviewEvent event) {
        Submission submission = event.getSubmission();
        Problem problem = event.getProblem();

        Long submissionId = submission.getId();

        log.info("Requesting AI review via OpenAIService for submissionId: {}", submissionId);

        // 1. OpenAIService를 통해 리뷰 내용 생성
        String aiComment = openAIService.generateCodeReview(submission, problem);

        // 2. 리뷰 저장 DTO 생성
        CreateReviewRequestDto reviewRequest = CreateReviewRequestDto.builder()
            .submissionId(submissionId)
            .content("[AI Review] \n" + aiComment)
            .build();

        // 3. 리뷰 저장
        try {
            reviewService.createReviewByBot(1L, reviewRequest);
            log.info("AI review saved successfully for submissionId: {}", submissionId);
        } catch (Exception e) {
            log.error("Failed to save AI review for submissionId: {}", submissionId, e);
        }
    }
}
