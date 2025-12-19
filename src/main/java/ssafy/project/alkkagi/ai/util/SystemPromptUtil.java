package ssafy.project.alkkagi.ai.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class SystemPromptUtil {

    private final ResourceLoader resourceLoader;

    public String loadTextFile(String path) {
        try {
            Resource resource = resourceLoader.getResource(path);
            return StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("Failed to load txt file", e);
            return "";
        }
    }
}
