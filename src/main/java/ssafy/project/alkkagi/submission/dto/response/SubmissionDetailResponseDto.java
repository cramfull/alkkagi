package ssafy.project.alkkagi.submission.dto.response;


import ssafy.project.alkkagi.submission.entity.Algorithm;
import ssafy.project.alkkagi.submission.entity.Submission;

import java.time.LocalDateTime;
import java.util.List;

public record SubmissionDetailResponseDto(
        Long submissionId,
        Long programProblemId,
        Long userId,
        String language,
        String code,
        String strategy,
        Long execTime,
        Long memory,
        Boolean isSuccess,
        Long viewCount,
        LocalDateTime createAt,
        LocalDateTime modifiedAt,
        List<AlgorithmResponseDto> algorithmList
) {
    public static SubmissionDetailResponseDto from(Submission submission,
                                                   List<Algorithm> usedAlgorithmList) {
        return new SubmissionDetailResponseDto(
                submission.getId(),
                submission.getCampaignProblemId(),
                submission.getUserId(),
                submission.getLanguage(),
                submission.getCode(),
                submission.getStrategy(),
                submission.getExecTime(),
                submission.getMemory(),
                submission.getIsSuccess(),
                submission.getViewCount(),
                submission.getCreatedAt(),
                submission.getModifiedAt(),
                usedAlgorithmList.stream().map(AlgorithmResponseDto::from).toList());
    }
}
