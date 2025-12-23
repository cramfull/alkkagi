package ssafy.project.alkkagi.notification.entity;

import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Notification {
    private Long id;
    private Long receiverId;
    private NotificationType notificationType;
    private NotificationPayload notificationPayload;
    private String message;
    private Boolean isRead;
    private LocalDateTime createdAt;
}
