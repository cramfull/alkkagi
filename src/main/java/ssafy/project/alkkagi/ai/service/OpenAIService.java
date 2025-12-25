package ssafy.project.alkkagi.ai.service;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import ssafy.project.alkkagi.ai.dto.ChatDto;
import ssafy.project.alkkagi.ai.repository.ChatMapper;
import ssafy.project.alkkagi.ai.util.AlkkagiBotType;
import ssafy.project.alkkagi.ai.util.TextLoaderUtil;
import ssafy.project.alkkagi.commons.utils.S3Service;
import ssafy.project.alkkagi.problem.entity.Problem;
import ssafy.project.alkkagi.submission.entity.Submission;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpenAIService {

    private final OpenAiChatModel openAiChatModel;
    private final ChatMemoryRepository chatMemoryRepository;
    private final ChatMapper chatMapper;
    private final TextLoaderUtil textLoaderUtil;
    private final S3Service s3Service;

    private final VectorStore vectorStore;

    private final static String OPEN_AI_MODEL = "gpt-4.1";

    public Flux<String> generateStream(String userId, String requestType, String userInput) {

        // 1. ChatClient 생성
        ChatClient chatClient = ChatClient.builder(openAiChatModel)
            .defaultOptions(OpenAiChatOptions.builder()
                .model(OPEN_AI_MODEL)
                .temperature(0.6)
                .build())
            .build();

        // 2. [Persona] System Prompt 로드 (.txt 파일)
        AlkkagiBotType alkkagiBotType = AlkkagiBotType.fromValue(requestType);
        String systemPromptText = textLoaderUtil.loadTextFile(alkkagiBotType.getFilePath());

        // 3. ChatMemory (대화 내역) 구성
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
            .maxMessages(10)
            .chatMemoryRepository(chatMemoryRepository)
            .build();

        chatMemory.add(userId, new UserMessage(userInput));
        List<Message> historyMessages = chatMemory.get(userId);

        // 4. 메시지 리스트 구성 (System Prompt + History)
        List<Message> promptMessages = new ArrayList<>();
        promptMessages.add(new SystemMessage(systemPromptText));
        promptMessages.addAll(historyMessages);

        // 5. [핵심] Advisor(RAG) 리스트 생성
        // 체이닝 에러를 방지하기 위해 Advisor 리스트를 먼저 만듭니다.
        List<Advisor> advisorList = new ArrayList<>();

        if (shouldUseRag(alkkagiBotType)) {
            log.info("RAG 활성화: Type={}, Query={}", alkkagiBotType, userInput);

            SearchRequest searchRequest = SearchRequest.builder()
                .query(userInput)
                .topK(2)                // 상위 3개 문서 참조
                .similarityThreshold(0.5)
                .build();

            // 리스트에 RAG Advisor 추가
            advisorList.add(QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(searchRequest)
                .build());
        }

        // 6. 요청 및 스트리밍 (체이닝 끊김 없이 한 번에 호출)
        StringBuilder responseBuffer = new StringBuilder();

        // 미리 만들어둔 DTO (User)
        ChatDto userChatDto = ChatDto.builder()
            .userId(userId)
            .type(MessageType.USER)
            .content(userInput)
            .build();

        return chatClient.prompt()
            .messages(promptMessages)                // 페르소나 + 대화내역
            .advisors(advisorList.toArray(new Advisor[0])) // RAG Advisor (있으면 적용, 없으면 패스)
            .stream()
            .content()
            .map(token -> {
                responseBuffer.append(token);
                return token;
            })
            .doOnComplete(() -> {
                String finalResponse = responseBuffer.toString();

                // Memory 저장
                chatMemory.add(userId, new AssistantMessage(finalResponse));
                chatMemoryRepository.saveAll(userId, chatMemory.get(userId));

                // DB 로그 저장
                ChatDto assistantChatDto = ChatDto.builder()
                    .userId(userId).type(MessageType.ASSISTANT).content(finalResponse).build();
                chatMapper.insertChatLogs(List.of(userChatDto, assistantChatDto));
            })
            .doOnError(e -> {
                if (e instanceof WebClientResponseException w) {
                    log.error("OpenAI API Error: {}", w.getResponseBodyAsString());
                } else {
                    log.error("Stream Error", e);
                }
            });
    }

    // 어떤 봇 타입일 때 RAG(검색)를 사용할지 결정
    private boolean shouldUseRag(AlkkagiBotType type) {
        // FAQ 등 '도메인 지식'이 필요한 봇만 true
        return type == AlkkagiBotType.FAQ;
//        ||type == ChatBotType.ALGORITHM_STRATEGY_BOT;
        // 추후 확장. 코드 데이터 RAG로 전략 생성
    }

    public String generateCodeReview(Submission submission, Problem problem) {
        ChatClient chatClient = ChatClient.builder(openAiChatModel)
            .defaultOptions(OpenAiChatOptions.builder()
                .model(OPEN_AI_MODEL)
                .temperature(0.5)
                .build())
            .build();

        String systemPrompt = textLoaderUtil.loadTextFile(
            AlkkagiBotType.ALGORITHM_REVIEW_BOT.getFilePath());

        String userPrompt = textLoaderUtil.loadTextFile(
            AlkkagiBotType.ALGORITHM_REVIEW_BOT_USER.getFilePath());

        String userCode = s3Service.downloadText(submission.getCode());

        String userInputPrompt = String.format(userPrompt,
            problem.getPlatformType().name(),
            problem.getProblemNo(),
            problem.getProblemLink(),
            submission.getLanguage(),
            submission.getIsSuccess(),
            submission.getExecTime(),
            submission.getMemory(),
            submission.getStrategy(),
            userCode);

        try {
            return chatClient.prompt()
                .system(systemPrompt)
                .user(userInputPrompt)
                .call()
                .content();
        } catch (Exception e) {
            log.info("AI Code Review Generation Failed", e);
            return "죄송해요! AI 리뷰 생성 도중 잠시 문제가 발생했어요. \n 곧 처리해드릴게요!";
        }

    }
}