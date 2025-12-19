package ssafy.project.alkkagi.ai.service;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import ssafy.project.alkkagi.ai.dto.ChatDto;
import ssafy.project.alkkagi.ai.repository.ChatMapper;
import ssafy.project.alkkagi.ai.util.ChatBotType;
import ssafy.project.alkkagi.ai.util.SystemPromptUtil;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpenAIService {

    private final OpenAiChatModel openAiChatModel;
    private final ChatMemoryRepository chatMemoryRepository;
    private final ChatMapper chatMapper;
    private final SystemPromptUtil systemPromptUtil;

    private final static String OPEN_AI_MODEL = "gpt-5-nano";

    // 실제 사용할 Stream 기반 응답
    public Flux<String> generateStream(String userId, String requestType, String userInput) {
        ChatClient chatClient = ChatClient.create(openAiChatModel);

        // System Prompt
        ChatBotType chatBotType = ChatBotType.fromValue(requestType);
        String systemPrompt = systemPromptUtil.loadTextFile(chatBotType.getFilePath());

        // 전체 대화 저장용 - User Request
        ChatDto userChatDto = ChatDto.builder().userId(userId).type(MessageType.USER).content(userInput).build();

        // 메시지
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
            .maxMessages(10)
            .chatMemoryRepository(chatMemoryRepository)
            .build();
        chatMemory.add(userId, new UserMessage(userInput)); // 신규 메시지도 추가

        // 시스템 프롬프트 추가
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(systemPrompt));
        messages.addAll(chatMemory.get(userId));

        // 옵션
        OpenAiChatOptions options = OpenAiChatOptions.builder()
            .model(OPEN_AI_MODEL)
            .temperature(1.0)
            .build();

        // 프롬프트
        Prompt prompt = new Prompt(messages, options);

        // [추가] 실제 OpenAI로 전송될 프롬프트 로그 찍기
        log.info("======= [OpenAI Request Prompt] =======");
        prompt.getInstructions().forEach(message -> {
            log.info("Role: [{}] | Content: {}", message.getMessageType(), message.getText());
        });
        log.info("Options: Model={}, Temp={}", options.getModel(), options.getTemperature());
        log.info("=======================================");

        // 응답 메시지를 저장할 임시 버퍼
        StringBuilder responseBuffer = new StringBuilder();

        // 요청 및 응답
        return chatClient.prompt(prompt)
            .stream()
            .content()
            .map(token -> {
                responseBuffer.append(token);
                return token;
            })
            .doOnComplete(() -> {
                // chatMemory 저장
                chatMemory.add(userId, new AssistantMessage(responseBuffer.toString()));
                chatMemoryRepository.saveAll(userId, chatMemory.get(userId));

                // 전체 대화 저장용 - AI Response
                ChatDto assistantChatDto = ChatDto.builder().userId(userId)
                    .type(MessageType.ASSISTANT).content(
                        responseBuffer.toString()).build();

                chatMapper.insertChatLogs(List.of(userChatDto, assistantChatDto));
            })
            .doOnError(e-> {
                if (e instanceof WebClientResponseException w) {
                    log.error("OpenAI 400 status={}, body={}", w.getStatusCode(), w.getResponseBodyAsString());
                } else {
                    log.error("OpenAI error", e);
                }
            });

    }
}
