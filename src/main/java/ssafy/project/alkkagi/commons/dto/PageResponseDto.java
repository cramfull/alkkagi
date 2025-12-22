package ssafy.project.alkkagi.commons.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

public record PageResponseDto<T>(
    List<T> content,
    PageInfo page,
    @JsonIgnoreProperties
    SortInfo sort
) {
    public static <T> PageResponseDto<T> of(List<T> content, PageInfo page, SortInfo sort) {
        return new PageResponseDto<>(content, page, sort);
    }
}