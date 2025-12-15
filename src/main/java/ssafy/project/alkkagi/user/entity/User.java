package ssafy.project.alkkagi.user.entity;

import jakarta.annotation.Nullable;
import lombok.*;
import ssafy.project.alkkagi.user.service.impl.UserServiceImpl;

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
    private String profileImage = UserServiceImpl.DEFAULT_USER_IMAGE; // 좀 멍청한 방식인데 봐도 이해해주십셔 푸하학

    private String nickname;

    @Builder.Default
    private UserRole userRole = UserRole.USER;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    @Builder.Default
    private UserStatus userStatus = UserStatus.ACTIVE;

    public void updateUserInfo(String nickname, String description) {
        this.nickname = nickname;
        this.description = description;
    }

    public void updateProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

}
