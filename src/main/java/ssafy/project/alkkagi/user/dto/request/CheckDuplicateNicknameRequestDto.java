package ssafy.project.alkkagi.user.dto.request;

import lombok.*;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class CheckDuplicateNicknameRequestDto {

    private String nickname;

}
