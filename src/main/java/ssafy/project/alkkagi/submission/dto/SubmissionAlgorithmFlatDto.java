package ssafy.project.alkkagi.submission.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ssafy.project.alkkagi.submission.entity.Algorithm;

@Getter
@NoArgsConstructor
public class SubmissionAlgorithmFlatDto {
    private Long submissionId;
    private Long algorithmId;
    private String algorithmName;

    // Entity 변환 편의 메서드
    public Algorithm toAlgorithm() {
        return new Algorithm(algorithmId, algorithmName);
    }
}