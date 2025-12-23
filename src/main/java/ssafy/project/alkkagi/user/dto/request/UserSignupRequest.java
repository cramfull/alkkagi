package ssafy.project.alkkagi.user.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ssafy.project.alkkagi.user.entity.User;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class UserSignupRequest {
    private String email;
    private String password;
    private String nickname;
    private String authCode;

    // DTO -> Entity 변환 메서드 (빌더 패턴 활용)
    public User toEntity(String encryptedPassword) {
        return User.builder()
                .email(this.email)
                .password(encryptedPassword) // 암호화된 비밀번호 저장
                .nickname(this.nickname)
                .createdAt(LocalDateTime.now())
                .modifiedAt(LocalDateTime.now())
                .build();
    }
}
