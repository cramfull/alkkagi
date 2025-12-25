package ssafy.project.alkkagi.submission.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ssafy.project.alkkagi.campaign.entity.CampaignProblem;
import ssafy.project.alkkagi.campaign.entity.CampaignUser;
import ssafy.project.alkkagi.campaign.repository.CampaignProblemMapper;
import ssafy.project.alkkagi.campaign.repository.CampaignUserMapper;
import ssafy.project.alkkagi.submission.dto.ReviewCandidateQueryDto;
import ssafy.project.alkkagi.submission.dto.SubmissionAlgorithmFlatDto;
import ssafy.project.alkkagi.submission.dto.SubmissionProblemQueryDto;
import ssafy.project.alkkagi.submission.entity.Algorithm;
import ssafy.project.alkkagi.submission.entity.ReviewMatch;
import ssafy.project.alkkagi.submission.entity.Submission;
import ssafy.project.alkkagi.submission.event.SubmissionAIReviewEvent;
import ssafy.project.alkkagi.submission.repository.AlgorithmMapper;
import ssafy.project.alkkagi.submission.repository.ReviewMatchMapper;
import ssafy.project.alkkagi.submission.repository.SubmissionMapper;
import ssafy.project.alkkagi.submission.util.ReviewMatchRanker;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewMatchService {

    private final ReviewMatchRanker reviewMatchRanker;
    private final SubmissionMapper submissionMapper;
    private final AlgorithmMapper algorithmMapper;
    private final ReviewMatchMapper reviewMatchMapper;
    private final CampaignUserMapper campaignUserMapper;
    private final CampaignProblemMapper campaignProblemMapper;

    private final ApplicationEventPublisher applicationEventPublisher;

    @Transactional
    public void processDeadline(Long campaignProblemId) {
        log.info("Starting deadline processing for campaign_problem ID: {}", campaignProblemId);
        // 1. 미제출자(No-Show) 페널티 부여
        handleNoShowUsers(campaignProblemId);

        List<SubmissionProblemQueryDto> allSubmissionWithProblemList = submissionMapper.findAllLatestWithProblemByCampaignProblemId(campaignProblemId);

        List<Submission> allSubmissions = allSubmissionWithProblemList.stream()
            .map(SubmissionProblemQueryDto::getSubmission).toList();

        if (allSubmissions.isEmpty()) {
            log.info("No submissions found for campaignProblemId: {}", campaignProblemId);
            return;
        }

        // 2. AI 리뷰 이벤트 발행하여 새로운 트랜잭션으로 AI 리뷰 등록
        publishAiReviewEvents(allSubmissionWithProblemList);

        // 3. 제출자 대상 리뷰 매칭 로직 실행
        matchReviewers(allSubmissions, campaignProblemId);
    }

    private void publishAiReviewEvents(List<SubmissionProblemQueryDto> allSubmissions) {
        log.info("AI Review Events published for size = {}", allSubmissions.size());

        for (SubmissionProblemQueryDto sp : allSubmissions) {
            applicationEventPublisher.publishEvent(new SubmissionAIReviewEvent(sp.getSubmission(), sp.getProblem()));
        }
    }

    private void handleNoShowUsers(Long campaignProblemId) {
        List<CampaignUser> noShowUsers = campaignUserMapper.findNoShowUsersByProblemId(campaignProblemId);

        if (noShowUsers.isEmpty()) {
            log.info("No 'No-Show' users found for Problem ID: {}", campaignProblemId);
            return;
        }

        log.info("Found {} no-show users. Applying penalties...", noShowUsers.size());

        for (CampaignUser user : noShowUsers) {
            campaignUserMapper.updatePenaltyAndStatus(user.getUserId(), user.getCampaignId());
            log.info("Applied penalty to User ID: {}, Campaign ID: {}", user.getUserId(), user.getCampaignId());
        }
    }

    private void matchReviewers(List<Submission> allSubmissions, Long campaignProblemId) {

        if (allSubmissions.isEmpty()) {
            log.info("No submissions found for campaignProblemId: {}", campaignProblemId);
            return;
        }

        List<SubmissionAlgorithmFlatDto> flatDtoList = algorithmMapper.findAllAlgorithmsByCampaignId(campaignProblemId);
        Map<Long, List<Algorithm>> algorithmMap = flatDtoList.stream()
            .collect(Collectors.groupingBy(
                SubmissionAlgorithmFlatDto::getSubmissionId,
                Collectors.mapping(
                    SubmissionAlgorithmFlatDto::toAlgorithm,
                    Collectors.toList()
                )
            ));

        Map<String, List<Submission>> submissionsByLanguage = allSubmissions.stream()
            .collect(Collectors.groupingBy(Submission::getLanguage));

        List<ReviewMatch> finalMatches = new ArrayList<>();

        for (String language : submissionsByLanguage.keySet()) {
            List<Submission> groupSubmissions = submissionsByLanguage.get(language);

            log.info("Processing match for Language: {}, Users: {}", language, groupSubmissions.size());

            // 2명 미만이면 매칭 불가 (1명일 경우)
            if (groupSubmissions.size() < 2) {
                log.info("Not enough users for language {}. Skipping.", language);
                continue;
            }

            List<ReviewMatch> groupMatches = matchInternal(groupSubmissions, algorithmMap);
            finalMatches.addAll(groupMatches);
        }

        if (!finalMatches.isEmpty()) {
            reviewMatchMapper.saveAll(finalMatches);
            log.info("Saved {} matches.", finalMatches.size());
        }
    }

    private List<ReviewMatch> matchInternal(List<Submission> submissions, Map<Long, List<Algorithm>> algorithmMap) {
        int totalUsers = submissions.size();
        List<ReviewMatch> matches = new ArrayList<>();

        // 1. 인원이 너무 적을 경우 예외 처리
        if (totalUsers < 2) return matches;

        // 2. Ranker를 이용하여 '유사도 사슬(Diversity Chain)' 순서로 리스트 재정렬
        List<Submission> sortedSubmissions = sortSubmissionsBySimilarityChain(submissions, algorithmMap);

        // 3. 원형 매칭 (Circular Matching) 수행
        // 무조건 2개씩 매칭하되, 인원이 2명뿐이면 1개만 매칭 (1:1 교환)
        int targetCount = (totalUsers >= 3) ? 2 : 1;

        for (int i = 0; i < totalUsers; i++) {
            Submission reviewer = sortedSubmissions.get(i);

            for (int k = 1; k <= targetCount; k++) {
                // 모듈러 연산(%)으로 리스트 끝에서 앞으로 돌아감
                int targetIndex = (i + k) % totalUsers;
                Submission target = sortedSubmissions.get(targetIndex);

                matches.add(ReviewMatch.builder()
                    .isDone(Boolean.FALSE)
                    .reviewerId(reviewer.getUserId())
                    .revieweeId(target.getUserId())
                    .revieweeSubmissionId(target.getId())
                    .build());
            }
        }

        return matches;
    }

    /**
     * 핵심 로직 부분
     * Greedy Nearest Neighbor (Chain Sort)
     * 첫 번째 사람을 기준으로 가장 유사한(점수가 높은) 사람을 찾고,
     * 그 찾은 사람을 기준으로 다시 가장 유사한 사람을 찾아 꼬리를 물게 됨.
     * 결과적으로 리스트 상의 인접한 사람들은 서로 리뷰하기 가장 좋은(가장 다른) 대상이 됨.
     */
    private List<Submission> sortSubmissionsBySimilarityChain(
        List<Submission> originalList,
        Map<Long, List<Algorithm>> algorithmMap
    ) {
        if (originalList.isEmpty()) return new ArrayList<>();

        List<Submission> remaining = new ArrayList<>(originalList);
        List<Submission> chain = new ArrayList<>();

        Submission current = remaining.remove(0);
        chain.add(current);

        while (!remaining.isEmpty()) {
            List<ReviewCandidateQueryDto> candidates = new ArrayList<>();
            for (Submission target : remaining) {
                candidates.add(new ReviewCandidateQueryDto(
                    target,
                    getAlgorithmIds(algorithmMap, target.getId()),
                    0L, 0L
                ));
            }

            Submission bestMatch = reviewMatchRanker.findBestCandidate(
                current,
                algorithmMap.getOrDefault(current.getId(), Collections.emptyList()),
                candidates
            );

            if (bestMatch == null) {
                bestMatch = remaining.get(0);
            }

            chain.add(bestMatch);
            remaining.remove(bestMatch);

            current = bestMatch;
        }

        return chain;
    }

    private List<Long> getAlgorithmIds(Map<Long, List<Algorithm>> map, Long submissionId) {
        if (!map.containsKey(submissionId)) return Collections.emptyList();
        return map.get(submissionId).stream().map(Algorithm::getId).collect(Collectors.toList());
    }


    public List<CampaignProblem> getPendingMatches() {
        return campaignProblemMapper.findPendingMatches();
    }

    public void updateIsMatched(Long campaignProblemId) {
        campaignProblemMapper.updateIsMatched(campaignProblemId);
    }

}