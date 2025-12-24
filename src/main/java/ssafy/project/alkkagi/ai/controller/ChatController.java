package ssafy.project.alkkagi.ai.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import ssafy.project.alkkagi.ai.dto.ChatRequestDto;
import ssafy.project.alkkagi.ai.service.OpenAIService;
import ssafy.project.alkkagi.user.service.security.CustomUserDetails;

@Slf4j
@RestController
@RequestMapping("/api/v1/chats")
@RequiredArgsConstructor
public class ChatController {

    private final OpenAIService openAIService;
    private final VectorStore vectorStore;

    @ResponseBody
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> streamChat(
        @AuthenticationPrincipal CustomUserDetails customUserDetails,
        @RequestBody ChatRequestDto chatRequestDto
    ) {
        String userId = customUserDetails.getUserId().toString();
        log.info("userId = {}", userId);
        log.info("userInput = {}", chatRequestDto.getUserInput());
        return openAIService.generateStream(userId, chatRequestDto.getRequestType(), chatRequestDto.getUserInput())
            .map(content -> ServerSentEvent.<String>builder()
                .data(content)
                .build())
            .onErrorResume(e -> Flux.just(ServerSentEvent.<String>builder()
                .data("에러가 발생했습니다: " + e.getMessage())
                .build()));
    }

    // RagController.java 에 잠시 추가
    @GetMapping("/test-search")
    public ResponseEntity<?> testSearch(@RequestParam String query) {

        // 1. 임계값(Threshold) 없이 상위 5개 무조건 가져오기
        List<Document> results = vectorStore.similaritySearch(
            SearchRequest.builder()
                .query(query)
                .topK(5) // 상위 5개
                .similarityThreshold(0.3) // 점수 제한 없음 (무조건 가져옴)
                .build()
        );

        // 2. 결과가 비었는지 확인
        if (results.isEmpty()) {
            return ResponseEntity.ok("검색 결과가 0건입니다. (데이터 적재 문제)");
        }

        // 3. 점수와 내용 출력
        StringBuilder sb = new StringBuilder();
        sb.append("검색어: ").append(query).append("\n");
        sb.append("--------------------------------------------------\n");

        for (Document doc : results) {
            // *참고: Spring AI 일부 버전에서는 Metadata에 'score'나 'distance'가 들어있습니다.
            // ElasticsearchVectorStore 구현체에 따라 점수 확인 방법이 다를 수 있으나,
            // 우선 어떤 문서가 잡히는지 내용(Content)을 보는 것이 중요합니다.

            sb.append("[내용]: ").append(doc.getFormattedContent() + doc.getFormattedContent().length()).append("...\n");
            sb.append("[메타데이터]: ").append(doc.getMetadata()).append("\n");
            sb.append("--------------------------------------------------\n");
        }

        return ResponseEntity.ok(sb.toString());
    }
}
