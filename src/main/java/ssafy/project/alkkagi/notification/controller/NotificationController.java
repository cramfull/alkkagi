package ssafy.project.alkkagi.notification.controller;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ssafy.project.alkkagi.commons.dto.SuccessResponse;
import ssafy.project.alkkagi.notification.dto.request.NotificationDeleteRequestDto;
import ssafy.project.alkkagi.notification.dto.response.NotificationResponseDto;
import ssafy.project.alkkagi.notification.service.NotificationService;
import ssafy.project.alkkagi.user.service.security.CustomUserDetails;

@Slf4j
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // SSE 연결을 위해 TEXT_EVENT_STREAM_VALUE로 설정해야함
    @GetMapping(value = "/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info(String.valueOf(userDetails.getUserId()));
        return notificationService.subscribe(userDetails.getUserId());
    }


    @GetMapping("/lists")
    public SuccessResponse getAllNotifications(
        @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        List<NotificationResponseDto> notificationList = notificationService.findAllByUserId(
            userDetails.getUserId());
        return SuccessResponse.success("내 알람 조회 성공!", notificationList);
    }


    @GetMapping("/counts")
    public SuccessResponse getUnreadCount(
        @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        long count = notificationService.countUnreadNotifications(userDetails.getUserId());
        return SuccessResponse.success("알람 개수(배지) 조회 성공!", Map.of("notificationCount", count));
    }


    @PatchMapping("/{notificationId}/read")
    public SuccessResponse readNotification(@PathVariable Long notificationId) {
        notificationService.readNotification(notificationId);
        return SuccessResponse.success("알람 읽기 성공!", null);
    }


    @DeleteMapping
    public SuccessResponse deleteNotifications(
        @AuthenticationPrincipal CustomUserDetails userDetails,
        @RequestBody NotificationDeleteRequestDto notificationIds
    ) {
        notificationService.deleteNotifications(userDetails.getUserId(), notificationIds);
        return SuccessResponse.success("알람 삭제 성공!", null);
    }
}