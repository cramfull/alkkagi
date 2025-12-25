package ssafy.project.alkkagi.ai.util;

import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AlkkagiBotType {

    ALGORITHM_GUIDE("algorithm", "algorithm.txt"),
    ALGORITHM_STRATEGY_BOT("strategy","strategy.txt"),
    FAQ("faq","faq.txt"),
    ALGORITHM_REVIEW_BOT("review-bot", "review.txt"),
    ALGORITHM_REVIEW_BOT_USER("review-bot-user", "review-user.txt");

    private static final String BASE_PATH = "classpath:prompt/";

    private final String value;
    private final String fileName;

    public String getFilePath(){
        return BASE_PATH + this.fileName;
    }

    public static AlkkagiBotType fromValue(String requestType) {
        return Arrays.stream(AlkkagiBotType.values())
            .filter(type -> type.value.equalsIgnoreCase(requestType))
            .findFirst()
            .orElse(ALGORITHM_GUIDE);
    }
}
