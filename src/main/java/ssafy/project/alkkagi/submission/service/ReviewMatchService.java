package ssafy.project.alkkagi.submission.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ssafy.project.alkkagi.submission.dto.ReviewCandidateQueryDto;
import ssafy.project.alkkagi.submission.dto.SubmissionAlgorithmFlatDto;
import ssafy.project.alkkagi.submission.entity.Algorithm;
import ssafy.project.alkkagi.submission.entity.ReviewMatch;
import ssafy.project.alkkagi.submission.entity.Submission;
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

    @Transactional
    public void matchReviewers(Long campaignProblemId) {

        List<Submission> allSubmissions = submissionMapper.findAllLatestByCampaignProblemId(campaignProblemId);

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

        Map<Long, Integer> assignedCountMap = new HashMap<>();
        for (Submission s : submissions) {
            assignedCountMap.put(s.getId(), 0);
        }

        Collections.shuffle(submissions);

        for (int i = 0; i < totalUsers; i++) {
            Submission reviewer = submissions.get(i);

            int targetCount = 2;
            if (totalUsers % 2 != 0 && i == totalUsers - 1) {
                targetCount = 3;
            }

            List<ReviewCandidateQueryDto> candidates = new ArrayList<>();
            for (Submission target : submissions) {
                if (target.getId().equals(reviewer.getId())) continue;

                long currentAssignedCount = assignedCountMap.get(target.getId());

                candidates.add(new ReviewCandidateQueryDto(
                    target,
                    getAlgorithmIds(algorithmMap, target.getId()),
                    currentAssignedCount,
                    0L
                ));
            }

            List<Submission> rankedTargets = reviewMatchRanker.rankReviewerCandidates(
                reviewer,
                algorithmMap.getOrDefault(reviewer.getId(), Collections.emptyList()),
                candidates
            );

            List<Submission> selected = pickBestTargets(rankedTargets, assignedCountMap, targetCount);

            for (Submission target : selected) {
                matches.add(
                    ReviewMatch.builder()
                        .isDone(Boolean.FALSE)
                        .reviewerId(reviewer.getUserId())
                        .revieweeId(target.getUserId())
                        .revieweeSubmissionId(target.getId())
                        .build());

                assignedCountMap.put(target.getId(), assignedCountMap.get(target.getId()) + 1);
            }
        }

        return matches;
    }

    private List<Submission> pickBestTargets(
        List<Submission> rankedTargets,
        Map<Long, Integer> assignedCountMap,
        int limit
    ) {
        List<Submission> picked = new ArrayList<>();

        for (Submission candidate : rankedTargets) {
            if (picked.size() >= limit) break;

            int currentCount = assignedCountMap.getOrDefault(candidate.getId(), 0);
            if (currentCount < 2) {
                picked.add(candidate);
            }
        }

        if (picked.size() < limit) {
            for (Submission candidate : rankedTargets) {
                if (picked.size() >= limit) break;

                if (!picked.contains(candidate)) {
                    picked.add(candidate);
                }
            }
        }

        return picked;
    }

    private List<Long> getAlgorithmIds(Map<Long, List<Algorithm>> map, Long submissionId) {
        if (!map.containsKey(submissionId)) return Collections.emptyList();
        return map.get(submissionId).stream().map(Algorithm::getId).collect(Collectors.toList());
    }
}