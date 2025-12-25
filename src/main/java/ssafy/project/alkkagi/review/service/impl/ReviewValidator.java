package ssafy.project.alkkagi.review.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ssafy.project.alkkagi.commons.constant.Constant;
import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;
import ssafy.project.alkkagi.user.entity.User;
import ssafy.project.alkkagi.user.repository.UserMapper;
import ssafy.project.alkkagi.user.service.impl.SecurityService;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewValidator {

    private final SecurityService securityService;
    private final UserMapper userMapper;

    private static final int MIN_REVIEW_LENGTH = 5;
    private static final int MAX_REVIEW_LENGTH = 5000;
    private static final int MAX_LINE_LENGTH = 200;

    /**
     * 리뷰 내용 유효성 검증
     */
    public void validateReviewContent(String content, Long userId, String ip) {

        User user = userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("존재하는 유저가 없습니다.", ErrorCode.UNAUTHORIZED));

        // 1. 기본 null/empty 체크
        if (content == null || content.trim().isEmpty()) {
            String reason = "빈 리뷰 제출 시도";
            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), ip, reason
            );
            log.warn(securityWarning);

            securityService.recordFailedAccess(userId, ip, reason);
            throw new CustomException("리뷰 내용을 입력해주세요.", ErrorCode.BAD_REQUEST);
        }

        String trimmed = content.trim();

        // 2. 길이 체크
        if (trimmed.length() < MIN_REVIEW_LENGTH) {
            String reason = "너무 짧은 리뷰 제출 - " + trimmed.length() + "자";
            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), ip, reason
            );
            log.warn(securityWarning);

            securityService.recordFailedAccess(userId, ip, reason);
            throw new CustomException(
                    String.format("리뷰는 최소 %d자 이상이어야 합니다.", MIN_REVIEW_LENGTH),
                    ErrorCode.BAD_REQUEST
            );
        }

        if (trimmed.length() > MAX_REVIEW_LENGTH) {
            String reason = "과도하게 긴 리뷰 제출 - " + trimmed.length() + "자";
            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), ip, reason
            );
            log.warn(securityWarning);

            securityService.recordFailedAccess(userId, ip, reason);
            throw new CustomException(
                    String.format("리뷰는 최대 %d자까지 작성 가능합니다.", MAX_REVIEW_LENGTH),
                    ErrorCode.BAD_REQUEST
            );
        }

        // 3. 의미 없는 반복 체크
        if (hasExcessiveRepetition(trimmed)) {
            String reason = "의미 없는 반복 문자 리뷰";
            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), ip, reason
            );
            log.warn(securityWarning);

            securityService.recordFailedAccess(userId, ip, reason);
            throw new CustomException("유효하지 않은 리뷰입니다. (반복 문자 감지)", ErrorCode.BAD_REQUEST);
        }

        // 4. 한 줄이 너무 긴 경우 체크
        if (hasTooLongLine(trimmed)) {
            String reason = "비정상적으로 긴 줄 포함 리뷰";
            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), ip, reason
            );
            log.warn(securityWarning);

            securityService.recordFailedAccess(userId, ip, reason);
            throw new CustomException(
                    String.format("한 줄은 최대 %d자까지 작성 가능합니다.", MAX_LINE_LENGTH),
                    ErrorCode.BAD_REQUEST
            );
        }

    }

    /**
     * codeLine 검증
     */
    public void validateCodeLine(Integer codeLine) {
        if (codeLine != null && (codeLine < 1 || codeLine > 100000)) {
            throw new CustomException("유효하지 않은 코드 라인 번호입니다.", ErrorCode.BAD_REQUEST);
        }
    }

    private boolean hasExcessiveRepetition(String text) {
        int maxRepeat = 15;
        int count = 1;
        char prev = '\0';

        for (char c : text.toCharArray()) {
            if (c == prev && !Character.isWhitespace(c)) {
                count++;
                if (count >= maxRepeat) {
                    return true;
                }
            } else {
                count = 1;
            }
            prev = c;
        }
        return false;
    }

    private boolean hasTooLongLine(String text) {
        return Arrays.stream(text.split("\n"))
                .anyMatch(line -> line.length() > MAX_LINE_LENGTH);
    }


}