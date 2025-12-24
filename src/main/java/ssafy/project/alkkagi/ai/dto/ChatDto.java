package ssafy.project.alkkagi.ai.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.ai.chat.messages.MessageType;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatDto {
    private Long id;
    private String userId;
    private String content;
    private MessageType type;
    private LocalDateTime createdAt;

}