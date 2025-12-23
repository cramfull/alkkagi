package ssafy.project.alkkagi.submission.util;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ssafy.project.alkkagi.submission.dto.ReviewCandidateQueryDto;
import ssafy.project.alkkagi.submission.entity.Algorithm;
import ssafy.project.alkkagi.submission.entity.Submission;

@Component
public class ReviewMatchRanker {

    private static final double WEIGHT_AGING = 1.0;
    private static final double WEIGHT_SUCCESS = 4.0;
    private static final double WEIGHT_ALGORITHM = 3.0;
    private static final double WEIGHT_EXEC_TIME = 1.0;
    private static final double WEIGHT_MEMORY = 1.0;
    private static final double WEIGHT_VIEW_COUNT = 2.0;
    private static final double WEIGHT_REVIEW_COUNT = 50.0;
    private static final double WEIGHT_REQUIRE_REVIEW_COUNT = 50.0;

    public List<Submission> rankReviewerCandidates(
        Submission subjectSubmission,
        List<Algorithm> subjectAlgorithms,
        List<ReviewCandidateQueryDto> candidateList
    ) {
        List<ScoredSubmission> scoredSubmissionList = calculateScores(subjectSubmission, subjectAlgorithms, candidateList);

        return scoredSubmissionList.stream()
            .sorted((a, b) -> Double.compare(b.getTotalScore(), a.getTotalScore()))
            .map(ScoredSubmission::getSubmission)
            .collect(Collectors.toList());
    }


     // 정렬 없이 가장 점수가 높은(유사하지 않은) 1명만 반환 (O(N) 최적화)
    public Submission findBestCandidate(
        Submission subjectSubmission,
        List<Algorithm> subjectAlgorithms,
        List<ReviewCandidateQueryDto> candidateList
    ) {
        if (candidateList.isEmpty()) {
            return null;
        }

        List<ScoredSubmission> scoredSubmissionList = calculateScores(subjectSubmission, subjectAlgorithms, candidateList);

        return scoredSubmissionList.stream()
            .max((a, b) -> Double.compare(a.getTotalScore(), b.getTotalScore())) // 점수 높은 순 (오름차순의 Max)
            .map(ScoredSubmission::getSubmission)
            .orElse(null);
    }


    private List<ScoredSubmission> calculateScores(
        Submission subjectSubmission,
        List<Algorithm> subjectAlgorithms,
        List<ReviewCandidateQueryDto> candidateList
    ) {
        long minAge = Long.MAX_VALUE;
        long maxAge = Long.MIN_VALUE;
        long minExecDiff = Long.MAX_VALUE;
        long maxExecDiff = Long.MIN_VALUE;
        long minMemDiff = Long.MAX_VALUE;
        long maxMemDiff = Long.MIN_VALUE;
        long minVieCount = Long.MAX_VALUE;
        long maxVieCount = Long.MIN_VALUE;
        long minReviewCount = Long.MAX_VALUE;
        long maxReviewCount = Long.MIN_VALUE;
        long minRequireReviewCount = Long.MAX_VALUE;
        long maxRequireReviewCount = Long.MIN_VALUE;

        List<ScoredSubmission> scoredSubmissionList = new ArrayList<>(candidateList.size());
        Set<Long> subjectAlgorithmIdSet = subjectAlgorithms.stream()
            .map(Algorithm::getId)
            .collect(Collectors.toSet());

        for (ReviewCandidateQueryDto candidate : candidateList) {
            Submission candidateSubmission = candidate.submission();
            List<Long> candidateAlgorithmIdList = candidate.algorithmIdList();

            long age = Duration.between(candidateSubmission.getCreatedAt(), LocalDateTime.now()).toMillis();
            long execDiff = Math.abs(subjectSubmission.getExecTime() - candidateSubmission.getExecTime());
            long memDiff = Math.abs(subjectSubmission.getMemory()) - candidateSubmission.getMemory();
            long viewCount = candidateSubmission.getViewCount();
            long reviewCount = candidate.reviewCount();
            long requireReviewCount = candidate.requireReviewCount();

            minAge = Math.min(minAge, age);
            maxAge = Math.max(maxAge, age);
            minExecDiff = Math.min(minExecDiff, execDiff);
            maxExecDiff = Math.max(maxExecDiff, execDiff);
            minMemDiff = Math.min(minMemDiff, memDiff);
            maxMemDiff = Math.max(maxMemDiff, memDiff);
            minVieCount = Math.min(minVieCount, viewCount);
            maxVieCount = Math.max(maxVieCount, viewCount);
            minReviewCount = Math.min(minReviewCount, reviewCount);
            maxReviewCount = Math.max(maxReviewCount, reviewCount);
            minRequireReviewCount = Math.min(minRequireReviewCount, requireReviewCount);
            maxRequireReviewCount = Math.max(maxRequireReviewCount, requireReviewCount);

            scoredSubmissionList.add(
                ScoredSubmission.builder()
                    .submission(candidateSubmission)
                    .candidateAlgorithms(new HashSet<>(candidateAlgorithmIdList))
                    .age(age)
                    .execDiff(execDiff)
                    .memDiff(memDiff)
                    .viewCount(viewCount)
                    .reviewCount(reviewCount)
                    .requireReviewCount(requireReviewCount)
                    .build()
            );
        }

        for (ScoredSubmission scoredSubmission : scoredSubmissionList) {
            scoredSubmission.computeTotalScore(subjectSubmission, subjectAlgorithmIdSet, minAge,
                maxAge, maxExecDiff, maxMemDiff, minVieCount,
                maxVieCount, minReviewCount, maxReviewCount, minRequireReviewCount,
                maxRequireReviewCount);
        }

        return scoredSubmissionList;
    }


    @Getter
    @Builder
    @RequiredArgsConstructor
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    static class ScoredSubmission {

        private final Submission submission;
        private final long age;
        private final long execDiff;
        private final long memDiff;
        private final long viewCount;
        private final long reviewCount;
        private final long requireReviewCount;
        private final Set<Long> candidateAlgorithms;

        private double totalScore;

        public void computeTotalScore(
            Submission subjectSubmission,
            Set<Long> subjectAlgorithms,
            long minAge,
            long maxAge,
            long maxExecDiff,
            long maxMemDiff,
            long minViewCount,
            long maxViewCount,
            long minReviewCount,
            long maxReviewCount,
            long minRequireReviewCount,
            long maxRequireReviewCount
        ) {
            double ageScore = normalize(this.age, minAge, maxAge);
            double isSuccessScore = getIsSuccessDiff(subjectSubmission, this.submission) ? 1.0 : 0.0;
            double algoDiffScore = getAlgoDiff(subjectAlgorithms);
            double execTimeScore = (maxExecDiff == 0L) ? 0.0 : (double) execDiff / (double) maxExecDiff;
            double memoryScore = (maxMemDiff == 0L) ? 0.0 : (double) memDiff / (double) maxMemDiff;
            double viewCountScore = 1.0 - normalize(viewCount, minViewCount, maxViewCount);
            double reviewCountScore = 1.0 - normalize(reviewCount, minReviewCount, maxReviewCount);
            double requireReviewCountScore = 1.0 - normalize(requireReviewCount, minRequireReviewCount, maxRequireReviewCount);

            this.totalScore =
                WEIGHT_AGING * ageScore
                    + WEIGHT_SUCCESS * isSuccessScore
                    + WEIGHT_ALGORITHM * algoDiffScore
                    + WEIGHT_EXEC_TIME * execTimeScore
                    + WEIGHT_MEMORY * memoryScore
                    + WEIGHT_VIEW_COUNT * viewCountScore
                    + WEIGHT_REVIEW_COUNT * reviewCountScore
                    + WEIGHT_REQUIRE_REVIEW_COUNT * requireReviewCountScore;
        }

        private double normalize(long value, long minValue, long maxValue) {
            if (maxValue == minValue) {
                return 0.5;
            }
            return (double) (value - minValue) / (double) (maxValue - minValue);
        }

        private boolean getIsSuccessDiff(Submission subjectSubmission, Submission candidateSubmission) {
            Boolean subjectIsSuccess = subjectSubmission.getIsSuccess();
            Boolean candidateIsSuccess = candidateSubmission.getIsSuccess();

            if ((subjectIsSuccess == null) || (candidateIsSuccess == null)) {
                return false;
            }
            return !subjectIsSuccess.equals(candidateIsSuccess);
        }

        private double getAlgoDiff(Set<Long> subjectAlgorithms) {
            Set<Long> union = new HashSet<>(subjectAlgorithms);
            union.addAll(this.candidateAlgorithms);
            if (union.isEmpty()) {
                return 0.0;
            }

            Set<Long> inter = new HashSet<>(subjectAlgorithms);
            inter.retainAll(candidateAlgorithms);

            double similarity = (double) inter.size() / (double) union.size();
            return 1.0 - similarity;
        }
    }
}