package ssafy.project.alkkagi.notification.aop.generator;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ssafy.project.alkkagi.notification.entity.NotificationPayload;
import ssafy.project.alkkagi.notification.entity.NotificationType;

@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationCommand {
    private Long receiverId;
    private NotificationType notificationType;
    private NotificationPayload payload;
    String message;
}
