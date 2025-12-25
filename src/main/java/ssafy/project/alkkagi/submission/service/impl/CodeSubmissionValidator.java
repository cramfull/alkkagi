package ssafy.project.alkkagi.submission.service.impl;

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
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CodeSubmissionValidator {

    private final SecurityService securityService;
    private final UserMapper userMapper;

    // 언어별 최소/최대 코드 길이
    private static final Map<String, Integer> MIN_CODE_LENGTH = Map.of(
            "JAVA", 50,
            "CPP", 30,
            "JAVASCRIPT", 10,
            "PYTHON", 10
    );

    private static final int MAX_CODE_LENGTH = 50000; // 50KB
    private static final int MIN_MEANINGFUL_LINES = 3;

    /**
     * 코드 제출 유효성 검증
     */
    public void validateCodeSubmission(String code, String language, Long userId, String ip) {

        User user = userMapper.findById(userId)
                .orElseThrow(() -> new CustomException("존재하는 유저가 없습니다.", ErrorCode.UNAUTHORIZED));

        // 1. 기본 null/empty 체크
        if (code == null || code.trim().isEmpty()) {
            String reason = "빈 코드 제출 시도";
            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), ip, reason
            );
            log.warn(securityWarning);

            securityService.recordFailedAccess(userId, ip, reason);
            throw new CustomException("코드를 입력해주세요.", ErrorCode.BAD_REQUEST);
        }

        // 2. 최대 길이 체크
        if (code.length() > MAX_CODE_LENGTH) {
            String reason = "과도하게 긴 코드 제출 - " + code.length() + "자";
            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), ip, reason
            );
            log.warn(securityWarning);

            securityService.recordFailedAccess(userId, ip, reason);
            throw new CustomException("코드 길이는 50,000자를 초과할 수 없습니다.", ErrorCode.BAD_REQUEST);
        }

        // 3. 최소 길이 체크
        Integer minLength = MIN_CODE_LENGTH.getOrDefault(language.toUpperCase(), 10);
        if (code.length() < minLength) {
            String reason = "너무 짧은 코드 제출 - " + code.length() + "자 (" + language + ")";
            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), ip, reason
            );
            log.warn(securityWarning);

            securityService.recordFailedAccess(userId, ip, reason);
            throw new CustomException(
                    String.format("%s 코드는 최소 %d자 이상이어야 합니다.", language, minLength),
                    ErrorCode.BAD_REQUEST
            );
        }

        // 4. 의미 없는 반복 문자 체크
        if (hasExcessiveRepetition(code)) {
            String reason = "의미 없는 반복 문자 코드 제출";
            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), ip, reason
            );
            log.warn(securityWarning);

            securityService.recordFailedAccess(userId, ip, reason);
            throw new CustomException("유효하지 않은 코드입니다. (반복 문자 감지)", ErrorCode.BAD_REQUEST);
        }

        // 5. 최소 줄 수 체크
        long meaningfulLines = countMeaningfulLines(code);
        if (meaningfulLines < MIN_MEANINGFUL_LINES) {
            String reason = "의미 없는 코드 제출 - 유효 줄 수: " + meaningfulLines;
            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), ip, reason
            );
            log.warn(securityWarning);

            securityService.recordFailedAccess(userId, ip, reason);
            throw new CustomException(
                    String.format("최소 %d줄 이상의 의미있는 코드가 필요합니다.", MIN_MEANINGFUL_LINES),
                    ErrorCode.BAD_REQUEST
            );
        }

        // 6. 언어별 기본 구문 체크
        if (!hasBasicLanguageStructure(code, language)) {
            String reason = "잘못된 언어 구문 코드 제출 - " + language;
            String securityWarning = String.format(
                    Constant.SECURITY_WARN_TEMPLATE,
                    userId, user.getNickname(), ip, reason
            );
            log.warn(securityWarning);

            securityService.recordFailedAccess(userId, ip, reason);
            throw new CustomException(
                    String.format("%s의 기본 구문이 포함되지 않았습니다.", language),
                    ErrorCode.BAD_REQUEST
            );
        }
    }

    /**
     * 과도한 반복 문자 체크 (같은 문자가 20번 이상 연속)
     */
    private boolean hasExcessiveRepetition(String code) {
        int maxRepeat = 20;
        int count = 1;
        char prev = '\0';

        for (char c : code.toCharArray()) {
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

    /**
     * 의미있는 줄 수 카운트 (빈 줄, 주석만 있는 줄 제외)
     */
    private long countMeaningfulLines(String code) {
        return Arrays.stream(code.split("\n"))
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .filter(line -> !line.startsWith("//"))
                .filter(line -> !line.startsWith("#"))
                .filter(line -> !line.startsWith("/*"))
                .filter(line -> !line.startsWith("*"))
                .count();
    }

    /**
     * 언어별 기본 구문 존재 여부 체크
     */
    private boolean hasBasicLanguageStructure(String code, String language) {
        String upperLang = language.toUpperCase();
        String lowerCode = code.toLowerCase();

        switch (upperLang) {
            case "JAVA":
                return lowerCode.contains("class") || lowerCode.contains("interface");

            case "CPP":
            case "C++":
                return lowerCode.contains("#include") || lowerCode.contains("using namespace");

            case "JAVASCRIPT":
            case "JS":
                return lowerCode.contains("function") ||
                        lowerCode.contains("const") ||
                        lowerCode.contains("let") ||
                        lowerCode.contains("var") ||
                        lowerCode.contains("=>");

            case "PYTHON":
                return lowerCode.contains("def ") ||
                        lowerCode.contains("class ") ||
                        lowerCode.contains("import ");

            default:
                return true;
        }
    }
}