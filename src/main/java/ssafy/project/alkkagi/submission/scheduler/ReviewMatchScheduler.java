package ssafy.project.alkkagi.submission.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ssafy.project.alkkagi.campaign.entity.CampaignProblem;
import ssafy.project.alkkagi.campaign.repository.CampaignProblemMapper;
import ssafy.project.alkkagi.submission.service.ReviewMatchService;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReviewMatchScheduler {

    private final CampaignProblemMapper campaignProblemMapper;
    private final ReviewMatchService reviewMatchService;

    /**
     * 1분마다 실행되어 매칭 시기가 도래한 캠페인을 확인
     * (cron = "초 분 시 일 월 요일")
     */
    @Scheduled(fixedDelay = 36000000)
    public void runMatchScheduler() {
        // 1. 매칭 대상 조회 (end_date가 지났고, is_matched가 false인 건)
        List<CampaignProblem> targets = campaignProblemMapper.findPendingMatches();

        log.info("Found {} campaigns to match.", targets.size());

        if (targets.isEmpty()) {
            return;
        }

        log.info("Found {} campaigns to match.", targets.size());

        for (CampaignProblem cp : targets) {
            try {
                log.info("Starting review matching for Campaign Problem ID: {}", cp.getId());

                // 2. 매칭 로직 실행 (Service 호출)
                // (Service 메서드가 campaignId를 받는지 problemId를 받는지에 따라 인자 조절 필요)
                // 여기서는 cp.getCampaignId()를 넘긴다고 가정합니다.
                reviewMatchService.matchReviewers(cp.getId());

                // 3. 매칭 완료 상태 업데이트 (중복 실행 방지)
                campaignProblemMapper.updateIsMatched(cp.getId());

                log.info("Successfully matched and updated status for ID: {}", cp.getId());

            } catch (Exception e) {
                log.error("Error occurred while matching for ID: {}", cp.getId(), e);
                // 실패 시 is_matched를 false로 유지하여 다음 스케줄링 때 재시도 할지,
                // 별도 에러 처리를 할지 결정 필요
            }
        }
    }
}