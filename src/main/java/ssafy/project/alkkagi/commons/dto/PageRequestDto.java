package ssafy.project.alkkagi.commons.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PageRequestDto {
    private String sortBy;
    private String sortDirection;
    private Integer limit;
    private Integer offset;
}
