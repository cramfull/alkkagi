package ssafy.project.alkkagi.notification.repository;

import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import ssafy.project.alkkagi.notification.entity.NotificationType;

@Mapper
public interface NotificationTypeMapper {

    Optional<NotificationType> findByNotificationTypeName(String notificationTypeName);
}
