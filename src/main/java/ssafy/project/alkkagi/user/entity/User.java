package ssafy.project.alkkagi.user.entity;

import jakarta.annotation.Nullable;
import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class User {

    private Long id;

    private String email;

    private String password;

    @Builder.Default
    private String description = "안녕하세요!!";

    @Builder.Default
    private String profileImage = "https://s3...png";

    private String nickname;

    @Builder.Default
    private UserRole userRole = UserRole.USER;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    @Builder.Default
    private UserStatus userStatus = UserStatus.ACTIVE;

}
