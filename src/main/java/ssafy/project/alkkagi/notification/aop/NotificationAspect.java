package ssafy.project.alkkagi.notification.aop;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import ssafy.project.alkkagi.notification.dto.response.NotificationInfoDto;
import ssafy.project.alkkagi.notification.service.NotificationService;

@Aspect
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationAspect {

    private final NotificationService notificationService;

    @Pointcut("@annotation(ssafy.project.alkkagi.notification.aop.Notify)")
    public void notifyAnnotationPointcut(){}

    @Async
    @AfterReturning(pointcut = "notifyAnnotationPointcut()", returning = "result")
    public void notify(JoinPoint joinPoint, Object result) {
        if (result instanceof NotificationInfoDto notifyProxy) {
            notificationService.createAndSendNotification(
                notifyProxy.getReceiverId(),
                notifyProxy.getNotificationType(),
                notifyProxy.getNotificationPayload(),
                notifyProxy.getMessage()
            );
            log.info("AOP :: Notification Sent : type={}, receiver={}",
                notifyProxy.getNotificationType().name(), notifyProxy.getReceiverId());
        }

    }
}
