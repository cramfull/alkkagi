package ssafy.project.alkkagi.notification.aop.generator;

import ssafy.project.alkkagi.notification.entity.NotificationType;

public interface NotificationGenerator {
    NotificationType supports();
    NotificationCommand generate(Object result, Object[] args);
}
