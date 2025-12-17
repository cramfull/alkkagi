package ssafy.project.alkkagi.submission.dto.response;

import ssafy.project.alkkagi.submission.entity.Algorithm;

public record AlgorithmResponseDto(
        Long id,
        String name
) {
    public static AlgorithmResponseDto from(Algorithm algorithm) {
        return new AlgorithmResponseDto(
                algorithm.getId(),
                algorithm.getName()
        );
    }
}
