package ssafy.project.alkkagi.user.dto.response;

import java.util.List;

public record ListSearchUserResponseDto(
        List<SearchUserResponseDto> users
) {
}
