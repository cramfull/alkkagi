package ssafy.project.alkkagi.commons.utils;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.LayoutBase;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SlackCustomLayout extends LayoutBase<ILoggingEvent> {

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public String doLayout(ILoggingEvent event) {
        StringBuilder sb = new StringBuilder();

        // 1. 헤더 (레벨 및 시간)
        String emoji = getEmoji(event.getLevel().toString());
        sb.append(emoji).append(" *").append(event.getLevel()).append(" 발생*\n");
        sb.append("⏰ *시각*: ").append(LocalDateTime.now().format(TIME_FORMATTER)).append("\n\n");

        // 2. 메인 메시지
        // 서비스에서 만든 상세 정보(IP, ID 등)가 여기 출력됩니다.
        sb.append("💬 *상세 내용*:\n").append(event.getFormattedMessage()).append("\n\n");

        // 3. Exception 정보 (로그 메시지와 내용이 다를 때만 출력하여 중복 방지)
        if (event.getThrowableProxy() != null) {
            String exMsg = event.getThrowableProxy().getMessage();
            // 로그 메시지에 이미 예외 내용이 포함되어 있지 않은 경우에만 예외 타입 출력
            if (!event.getFormattedMessage().contains(exMsg)) {
                sb.append("⚠️ *추가 정보*: ").append(exMsg).append("\n");
            }
            sb.append("📛 *타입*: `").append(event.getThrowableProxy().getClassName()).append("`\n");
        }

        // 4. 발생 위치
        StackTraceElement[] caller = event.getCallerData();
        if (caller != null && caller.length > 0) {
            StackTraceElement element = caller[0];
            String className = element.getClassName();
            String simpleClassName = className.substring(className.lastIndexOf('.') + 1);
            sb.append("📍 *위치*: `").append(simpleClassName)
                    .append(".").append(element.getMethodName())
                    .append("():").append(element.getLineNumber()).append("`\n");
        }

        return sb.toString();
    }

    private String getEmoji(String level) {
        return switch (level) {
            case "ERROR" -> "🔥";
            case "WARN" -> "⚠️";
            case "INFO" -> "ℹ️";
            default -> "📌";
        };
    }
}