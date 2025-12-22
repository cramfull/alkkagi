package ssafy.project.alkkagi.ai.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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
}
