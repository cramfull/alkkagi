package ssafy.project.alkkagi.notification.dto.response;

import ssafy.project.alkkagi.notification.entity.NotificationPayload;
import ssafy.project.alkkagi.notification.entity.NotificationType;

public interface NotificationInfoDto {
    Long getReceiverId();
    NotificationType getNotificationType();
    String getMessage();
    NotificationPayload getNotificationPayload();
}
