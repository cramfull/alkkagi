package ssafy.project.alkkagi.user.entity;

import jakarta.annotation.Nullable;
import lombok.*;
import ssafy.project.alkkagi.commons.constant.Constant;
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
    private String profileImage = Constant.DEFAULT_USER_IMAGE_URL;

    private String nickname;

    @Builder.Default
    private UserRole userRole = UserRole.USER;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    @Builder.Default
    private UserStatus userStatus = UserStatus.ACTIVE;

    @Builder.Default // 걍놔둠,
    private Long blackCount = 0L;

    public void updateUserInfo(String nickname, String description) {
        this.nickname = nickname;
        this.description = description;
    }

    public void updateProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

}
