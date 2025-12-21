package ssafy.project.alkkagi.submission.dto.response;


import java.util.ArrayList;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ssafy.project.alkkagi.submission.entity.Algorithm;
import ssafy.project.alkkagi.submission.entity.Submission;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SubmissionDetailResponseDto{
        private Long submissionId;
        private Long programProblemId;
        private Long userId;
        private String language;
        private String code;
        private String strategy;
        private Long execTime;
        private Long memory;
        private Boolean isSuccess;
        private Long viewCount;
        private LocalDateTime createAt;
        private LocalDateTime modifiedAt;
        private List<AlgorithmResponseDto> algorithmList = new ArrayList<>();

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
