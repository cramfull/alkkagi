package ssafy.project.alkkagi.notification.aop.generator.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;
import ssafy.project.alkkagi.notification.aop.generator.NotificationCommand;
import ssafy.project.alkkagi.notification.aop.generator.NotificationGenerator;
import ssafy.project.alkkagi.notification.entity.NotificationPayload;
import ssafy.project.alkkagi.notification.entity.NotificationType;
import ssafy.project.alkkagi.review.dto.response.LikeReviewResponseDto;
import ssafy.project.alkkagi.review.entity.Review;
import ssafy.project.alkkagi.submission.entity.Submission;
import ssafy.project.alkkagi.submission.repository.SubmissionMapper;
import ssafy.project.alkkagi.user.entity.User;
import ssafy.project.alkkagi.user.repository.UserMapper;

@Component
@RequiredArgsConstructor
public class ReviewLikeNotificationGenerator implements NotificationGenerator {

    private final UserMapper userMapper;
    private final SubmissionMapper submissionMapper;

    @Override
    public NotificationType supports() {
        return NotificationType.REVIEW_LIKE;
    }

    @Override
    public NotificationCommand generate(Object result, Object[] args) {
        LikeReviewResponseDto likeReviewResponseDto = (LikeReviewResponseDto) result;
        Review review = likeReviewResponseDto.getReview();

        Submission submission = submissionMapper.findById(review.getSubmissionId())
            .orElseThrow(() -> new CustomException("존재하지 않는 제출입니다.",
                ErrorCode.SUBMISSION_NOT_FOUND));

        Long receiverId = submission.getUserId();
        if (receiverId == null) return null;

        User sender = userMapper.findById(review.getUserId())
            .orElseThrow(() -> new CustomException("존재하지 않는 유저입니다 : "+submission.getUserId(), ErrorCode.USER_NOT_FOUND));

        if (sender.getId().equals(receiverId)) {
            return null;
        }

        NotificationPayload payload = NotificationPayload.builder()
            .senderName(sender.getNickname())
            .senderProfileImage(sender.getProfileImage())
            .reviewId(review.getId())
            .submissionId(review.getSubmissionId())
            .campaignProblemId(submission.getCampaignProblemId())
            .userId(review.getUserId())
            .build();

        String message = sender.getNickname() + "님이 리뷰에 좋아요를 남겼어요.";

        return NotificationCommand.builder()
            .receiverId(receiverId)
            .notificationType(NotificationType.REVIEW_LIKE)
            .payload(payload)
            .message(message)
            .build();
    }
}
