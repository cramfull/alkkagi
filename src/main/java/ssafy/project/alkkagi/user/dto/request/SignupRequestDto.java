package ssafy.project.alkkagi.user.dto.request;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Builder
public class SignupRequestDto {

    private String email;

    private String password;

    private String nickname;

}