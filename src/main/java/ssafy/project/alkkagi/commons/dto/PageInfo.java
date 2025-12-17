package ssafy.project.alkkagi.commons.dto;


public record PageInfo(
    Integer number,
    Integer size,
    Long totalElements,
    Integer totalPages
) {

    public PageInfo(Integer number, Integer size, long totalElements) {
        this(
            number,
            size,
            totalElements,
            (size == null || size == 0) ? 0 : (int) Math.ceil((double) totalElements / size)
        );
    }
}
