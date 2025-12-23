package ssafy.project.alkkagi.notification.repository;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ssafy.project.alkkagi.notification.entity.Notification;

@Mapper
public interface NotificationMapper {

    void save(Notification notification);

    List<Notification> findAllByUserId(Long userId);

    void updateIsRead(Long notificationId);

    long countUnreadByUserId(Long userId);

    void deleteAllByIdsAndUserId(@Param("ids") List<Long> ids, @Param("userId") Long userId);
}
