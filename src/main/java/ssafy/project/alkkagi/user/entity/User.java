package ssafy.project.alkkagi.user.entity;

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

    private String profileImage;

    private String nickname;

    private UserRole userRole;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

}
