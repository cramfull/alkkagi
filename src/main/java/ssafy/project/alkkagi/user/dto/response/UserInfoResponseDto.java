package ssafy.project.alkkagi.user.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ssafy.project.alkkagi.user.entity.User;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UserInfoResponseDto {
    private Long userId;
    private String email;
    private String description;
    private String nickname;
    private String profileImage;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    // Entity -> DTO 변환 메서드
    public static UserInfoResponseDto from(User user) {
        return new UserInfoResponseDto(
            user.getId(),
            user.getEmail(),
            user.getDescription(),
            user.getNickname(),
            user.getProfileImage(),
            user.getCreatedAt(),
            user.getModifiedAt()
        );
    }
}