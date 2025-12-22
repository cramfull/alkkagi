package ssafy.project.alkkagi.submission.dto;

import java.util.List;
import ssafy.project.alkkagi.submission.entity.Submission;

public record ReviewCandidateQueryDto(
    Submission submission,
    List<Long> algorithmIdList,
    long reviewCount,        // ★ 핵심: 여기에 DB값이 아니라 Map의 실시간 카운트를 넣음
    long requireReviewCount  // 배치 작업이라 0으로 무시 가능
) {}