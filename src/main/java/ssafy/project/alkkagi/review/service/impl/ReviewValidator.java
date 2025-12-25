package ssafy.project.alkkagi.review.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;
import ssafy.project.alkkagi.user.service.impl.SecurityService;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewValidator {

    private final SecurityService securityService;

    private static final int MIN_REVIEW_LENGTH = 5;
    private static final int MAX_REVIEW_LENGTH = 5000;
    private static final int MAX_LINE_LENGTH = 200; // 한 줄 최대 길이

    /**
     * 리뷰 내용 유효성 검증
     */
    public void validateReviewContent(String content, Long userId, String ip) {

        // 1. 기본 null/empty 체크
        if (content == null || content.trim().isEmpty()) {
            securityService.recordFailedAccess(userId, ip, "빈 리뷰 제출 시도");
            throw new CustomException("리뷰 내용을 입력해주세요.", ErrorCode.BAD_REQUEST);
        }

        String trimmed = content.trim();

        // 2. 길이 체크
        if (trimmed.length() < MIN_REVIEW_LENGTH) {
            securityService.recordFailedAccess(userId, ip, "너무 짧은 리뷰 제출");
            throw new CustomException(
                    String.format("리뷰는 최소 %d자 이상이어야 합니다.", MIN_REVIEW_LENGTH),
                    ErrorCode.BAD_REQUEST
            );
        }

        if (trimmed.length() > MAX_REVIEW_LENGTH) {
            securityService.recordFailedAccess(userId, ip, "과도하게 긴 리뷰 제출");
            throw new CustomException(
                    String.format("리뷰는 최대 %d자까지 작성 가능합니다.", MAX_REVIEW_LENGTH),
                    ErrorCode.BAD_REQUEST
            );
        }

        // 3. 의미 없는 반복 체크
        if (hasExcessiveRepetition(trimmed)) {
            securityService.recordFailedAccess(userId, ip, "의미 없는 반복 문자 리뷰");
            throw new CustomException("유효하지 않은 리뷰입니다. (반복 문자 감지)", ErrorCode.BAD_REQUEST);
        }

        // 4. 한 줄이 너무 긴 경우 체크 (스팸 방지)
        if (hasTooLongLine(trimmed)) {
            securityService.recordFailedAccess(userId, ip, "비정상적으로 긴 줄 포함 리뷰");
            throw new CustomException(
                    String.format("한 줄은 최대 %d자까지 작성 가능합니다.", MAX_LINE_LENGTH),
                    ErrorCode.BAD_REQUEST
            );
        }

        // 5. URL 스팸 체크 (선택사항)
        if (hasExcessiveUrls(trimmed)) {
            securityService.recordFailedAccess(userId, ip, "URL 스팸 리뷰");
            throw new CustomException("리뷰에 과도한 링크가 포함되어 있습니다.", ErrorCode.BAD_REQUEST);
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

    private boolean hasExcessiveUrls(String text) {
        // http:// 또는 https://가 3개 이상이면 스팸으로 간주
        long urlCount = text.toLowerCase().split("http").length - 1;
        return urlCount >= 3;
    }
}