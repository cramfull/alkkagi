package ssafy.project.alkkagi.review.dto.response;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ssafy.project.alkkagi.problem.entity.DifficultyType;
import ssafy.project.alkkagi.problem.entity.PlatformType;
import ssafy.project.alkkagi.submission.dto.response.AlgorithmResponseDto;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RequireReviewResponseDto {
    private String campaignTitle;

    private PlatformType platformType;
    private String problemNo;
    private String problemTitle;
    private DifficultyType difficultyType;

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    private Long submissionId;
    private String language;
    private Boolean isSuccess;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    private Long viewCount;
    private List<AlgorithmResponseDto> algorithmList = new ArrayList<>();

    private Long reviewCount;
}
