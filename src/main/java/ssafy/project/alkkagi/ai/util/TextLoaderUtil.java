package ssafy.project.alkkagi.ai.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;

@Slf4j
@Component
@RequiredArgsConstructor
public class TextLoaderUtil {

    private final ResourceLoader resourceLoader;

    public String loadTextFile(String path) {
        try {
            Resource resource = resourceLoader.getResource(path);
            if (!resource.exists()) {
                log.warn("File not found at path: {}", path);
                return ""; // 파일이 없으면 빈 문자열 반환
            }
            return StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("Failed to load text file from path: {}", path, e);
            throw new CustomException("파일 로드 중 오류가 발생하였습니다." , ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }
}