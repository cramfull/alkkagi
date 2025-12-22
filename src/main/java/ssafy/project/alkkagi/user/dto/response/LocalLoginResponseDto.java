package ssafy.project.alkkagi.user.dto.response;

import lombok.Builder;
import ssafy.project.alkkagi.user.entity.User;

import java.time.LocalDateTime;

@Builder
public record LocalLoginResponseDto(
        Long userId,
        String email,
        String description,
        String nickname,
        String profileImage,
        LocalDateTime createdAt,
        LocalDateTime modifiedAt
) {
    public static LocalLoginResponseDto from(User user) {
        return new LocalLoginResponseDto(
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
