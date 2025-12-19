package ssafy.project.alkkagi.submission.dto.request;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SubmissionSearchCondition {

    // 1. 검색 필터 조건
    private Long userId;        // 내 제출 내역만 봐야 하므로 필수
    private Boolean isSuccess;  // 성공/실패 여부 (null이면 전체 조회)
    private String platform;    // 플랫폼 (BOJ, PROGRAMMERS 등) -> DB의 platform_type과 비교

    // 2. 정렬 및 페이징 조건
    private String sortBy;        // 정렬 기준 (createdAt, level 등)
    private String sortDirection; // 정렬 방향 (asc, desc)
    private Integer limit;        // 한 페이지에 가져올 개수
    private Integer offset;       // 몇 번째 데이터부터 가져올지 (건너뛸 개수)
}