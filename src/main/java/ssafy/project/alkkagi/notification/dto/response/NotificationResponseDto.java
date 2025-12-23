package ssafy.project.alkkagi.notification.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ssafy.project.alkkagi.notification.entity.Notification;
import ssafy.project.alkkagi.notification.entity.NotificationPayload;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationResponseDto {
    private Long id;
    private String type;
    private NotificationPayload payload;
    private String message;
    private Boolean isRead;
    private String createdAt;

    public static NotificationResponseDto create(Long id, String type, NotificationPayload payload,
        String message, Boolean isRead, String createdAt) {
        return new NotificationResponseDto(id, type, payload, message, isRead, createdAt);
    }

    public static NotificationResponseDto from(Notification notification) {
        return create(notification.getId(), notification.getNotificationType().name(),
            notification.getNotificationPayload(), notification.getMessage(),
            notification.getIsRead(), notification.getCreatedAt().toString());
    }
}
