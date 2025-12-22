package ssafy.project.alkkagi.submission.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ssafy.project.alkkagi.submission.entity.Algorithm;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AlgorithmResponseDto {

    private Long id;
    private String name;

    public static AlgorithmResponseDto from(Algorithm algorithm) {
        return new AlgorithmResponseDto(
                algorithm.getId(),
                algorithm.getName()
        );
    }
}
