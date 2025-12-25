package ssafy.project.alkkagi.notification.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;
import ssafy.project.alkkagi.notification.dto.request.NotificationDeleteRequestDto;
import ssafy.project.alkkagi.notification.dto.response.NotificationResponseDto;
import ssafy.project.alkkagi.notification.entity.Notification;
import ssafy.project.alkkagi.notification.entity.NotificationPayload;
import ssafy.project.alkkagi.notification.entity.NotificationType;
import ssafy.project.alkkagi.notification.repository.NotificationMapper;
import ssafy.project.alkkagi.notification.repository.NotificationTypeMapper;
import ssafy.project.alkkagi.notification.repository.SseEmitterRepository;
import ssafy.project.alkkagi.user.entity.User;
import ssafy.project.alkkagi.user.repository.UserMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    // SSE 연결 지속 시간
    private static final Long DEFAULT_TIMEOUT = 60L * 1000 * 60; // 1시간

    private final SseEmitterRepository sseEmitterRepository;
    private final NotificationMapper notificationMapper;
    private final NotificationTypeMapper notificationTypeMapper;
    private final UserMapper userMapper;

    public SseEmitter subscribe(Long userId) {
        User user = userMapper.findById(userId)
            .orElseThrow(() -> new CustomException("userId에 해당하는 데이터가 DB에 없습니다.",
                ErrorCode.USER_NOT_FOUND));

        String emitterId = userId + "_" + System.currentTimeMillis();
        SseEmitter emitter = sseEmitterRepository.save(emitterId, new SseEmitter(DEFAULT_TIMEOUT));

        emitter.onCompletion(() -> sseEmitterRepository.deleteById(emitterId));
        emitter.onTimeout(() -> sseEmitterRepository.deleteById(emitterId));
        emitter.onError((e) -> sseEmitterRepository.deleteById(emitterId));

        // 503 Service Unavailable 방지용 더미 이벤트 전송
        sendToClient(emitterId, emitter, "INIT", NotificationResponseDto.create(
            0L, "SYSTEM", null, "SSE IS CONNECTED", false, LocalDateTime.now().toString()
        ));
        return emitter;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void createAndSendNotification(
        Long userId,
        NotificationType notificationType,
        NotificationPayload payload,
        String message
    ) {
        User user = userMapper.findById(userId)
            .orElseThrow(() -> new CustomException("userId에 해당하는 데이터가 DB에 없습니다.",
                ErrorCode.USER_NOT_FOUND));

        Notification notification = Notification.builder()
            .receiverId(userId)
            .notificationType(notificationType)
            .notificationPayload(payload)
            .message(message)
            .isRead(false)
            .createdAt(LocalDateTime.now())
            .build();

        // 1. DB에 알림 저장
        notificationMapper.save(notification);

        // 알림 받는 유저의 모든 연결(Emitter) 찾기
        String receiverId = String.valueOf(notification.getReceiverId());
        Map<String, SseEmitter> emitters = sseEmitterRepository.findAllEmitterStartWithByUserId(
            receiverId);

        // 연결된 모든 클라이언트에게 알림 전송
        emitters.forEach((id, emitter) -> {
            sendToClient(id, emitter, "NOTIFICATION", NotificationResponseDto.from(notification));
        }); // 프론트는 NOTIFICATION이라는 이름으로 이벤트 리스너를 등록
    }

    private void sendToClient(String emitterId, SseEmitter emitter, String eventName,
        NotificationResponseDto data) {
        try {
            emitter.send(
                SseEmitter.event()
                    .id(String.valueOf(data.getId()))
                    .name(eventName)
                    .data(data));
        } catch (IOException e) {
            sseEmitterRepository.deleteById(emitterId);
            log.warn("SSE send failed, removing emitter. emitterId={}, error={}", emitterId,
                e.toString());
        }
    }

    @Transactional(readOnly = true)
    public List<NotificationResponseDto> findAllByUserId(Long userId) {
        return notificationMapper.findAllByUserId(userId).stream().map(NotificationResponseDto::from).toList();
    }

    @Transactional
    public void readNotification(Long id) {
        notificationMapper.updateIsRead(id);
    }

    @Transactional(readOnly = true)
    public long countUnreadNotifications(Long userId) {
        return notificationMapper.countUnreadByUserId(userId);
    }

    @Transactional
    public void deleteNotifications(Long userId, NotificationDeleteRequestDto notificationIds) {
        if (notificationIds == null || notificationIds.getNotificationIds().isEmpty()) {
            return;
        }
        notificationMapper.deleteAllByIdsAndUserId(notificationIds.getNotificationIds(), userId);
    }
}
