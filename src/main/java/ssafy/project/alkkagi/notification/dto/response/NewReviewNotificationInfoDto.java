package ssafy.project.alkkagi.notification.dto.response;

import ssafy.project.alkkagi.notification.entity.NotificationPayload;
import ssafy.project.alkkagi.notification.entity.NotificationType;

public class NewReviewNotificationInfoDto implements NotificationInfoDto{
    private Long receiverId;

    private String senderName;
    private String senderProfileImage;

    private Long submissionId;
    private Long campaignProblemId;
    private Long reviewId;

    @Override
    public Long getReceiverId() {
        return this.receiverId;
    }

    @Override
    public NotificationType getNotificationType() {
        return NotificationType.NEW_REVIEW;
    }

    @Override
    public String getMessage() {
        return String.format("%s님이 새로운 리뷰를 남겼습니다.", senderName);
    }

    @Override
    public NotificationPayload getNotificationPayload() {
        return NotificationPayload.builder()
            .senderName(this.senderName)
            .senderProfileImage(this.senderProfileImage)
            .submissionId(this.submissionId)
            .campaignProblemId(this.campaignProblemId)
            .reviewId(this.reviewId)
            .build();
    }
}
