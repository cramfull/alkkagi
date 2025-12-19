package ssafy.project.alkkagi.ai.util;

import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ChatBotType {

    ALGORITHM_GUIDE("algorithm", "algorithm.txt"),
    ALGORITHM_STRATEGY_BOT("strategy","strategy.txt"),
    ALGORITHM_HINT_BOT("hint","hint.txt"),
    FAQ("faq","faq.txt"),
    MOTIVATOR("motivator","motivator.txt");

    private static final String BASE_PATH = "classpath:prompt/";

    private final String value;
    private final String fileName;

    public String getFilePath(){
        return BASE_PATH + this.fileName;
    }

    public static ChatBotType fromValue(String requestType) {
        return Arrays.stream(ChatBotType.values())
            .filter(type -> type.value.equalsIgnoreCase(requestType))
            .findFirst()
            .orElse(ALGORITHM_GUIDE);
    }
}
