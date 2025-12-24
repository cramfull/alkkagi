package ssafy.project.alkkagi.user.entity;

import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class BlackListUser {
    private Long id;
    private Long userId;
    private String userIp;
    private LocalDateTime blockedAt;
    private String reason;
}
