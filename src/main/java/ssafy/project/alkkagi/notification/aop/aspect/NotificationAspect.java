package ssafy.project.alkkagi.notification.aop.aspect;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import ssafy.project.alkkagi.notification.aop.generator.NotificationCommand;
import ssafy.project.alkkagi.notification.aop.generator.NotificationGenerator;
import ssafy.project.alkkagi.notification.aop.generator.NotificationGeneratorRegistry;
import ssafy.project.alkkagi.notification.entity.NotificationInfo;
import ssafy.project.alkkagi.notification.service.NotificationService;

@Aspect
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationAspect {

    private final NotificationGeneratorRegistry notificationGeneratorRegistry;
    private final NotificationService notificationService;

    @Around("@annotation(notify)")
    public Object notifyAround(ProceedingJoinPoint pjp, Notify notify) throws Throwable{
        Object result = pjp.proceed();

        if (!(result instanceof NotificationInfo)) {
            return result;
        }

        try {
            NotificationGenerator generator = notificationGeneratorRegistry.get(notify.type());
            NotificationCommand notificationCommand = generator.generate(result, pjp.getArgs());
            if (notificationCommand == null || notificationCommand.getReceiverId() == null) return result;

            notificationService.createAndSendNotification(
                notificationCommand.getReceiverId(),
                notificationCommand.getNotificationType(),
                notificationCommand.getPayload(),
                notificationCommand.getMessage()
            );

            log.info("notify sent type={}, receiver={}",
                notificationCommand.getNotificationType(), notificationCommand.getReceiverId());
        } catch (Exception e) {
            log.error("notify failed type={}", notify.type(), e);
        }

        return result;
    }
}
