
package com.printelligence.pr_intelligence_backend.kafka;

import com.printelligence.pr_intelligence_backend.entity.PullRequestFile;
import com.printelligence.pr_intelligence_backend.entity.ReviewJob;
import com.printelligence.pr_intelligence_backend.repository.PullRequestFileRepository;
import com.printelligence.pr_intelligence_backend.repository.ReviewJobRepository;
import com.printelligence.pr_intelligence_backend.repository.ReviewFindingRepository;
import com.printelligence.pr_intelligence_backend.ai.AIReviewOrchestrationService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class KafkaConsumerService {

    private final ReviewJobRepository reviewJobRepository;
    private final PullRequestFileRepository pullRequestFileRepository;
    private final ReviewFindingRepository reviewFindingRepository;
    private final AIReviewOrchestrationService orchestrationService;

    private static final Logger logger =
            LoggerFactory.getLogger(KafkaConsumerService.class);

    public KafkaConsumerService(
            ReviewJobRepository reviewJobRepository,
            PullRequestFileRepository pullRequestFileRepository,
            ReviewFindingRepository reviewFindingRepository,
            AIReviewOrchestrationService orchestrationService) {

        this.reviewJobRepository = reviewJobRepository;
        this.pullRequestFileRepository = pullRequestFileRepository;
        this.reviewFindingRepository = reviewFindingRepository;
        this.orchestrationService = orchestrationService;
    }

    @KafkaListener(
            topics = "pr-review-jobs",
            groupId = "pr-review-consumer-group"
    )
    public void consumeReviewJob(String message) {

        if (message == null || !message.contains(":")) {
            logger.warn(
                    "Ignoring legacy or invalid Kafka message: {}",
                    message
            );
            return;
        }

        String[] parts = message.split(":", 2);

        Long reviewJobId;
        String attemptId;

        try {
            reviewJobId = Long.parseLong(parts[0]);
            attemptId = UUID.fromString(parts[1]).toString();
        } catch (IllegalArgumentException exception) {
            logger.warn(
                    "Ignoring invalid review job message: {}",
                    message
            );
            return;
        }

        LocalDateTime claimTime = LocalDateTime.now();

        int claimedRows = claimPendingJob(
                reviewJobId,
                attemptId,
                claimTime
        );

        if (claimedRows == 0) {
            logger.info(
                    "Review Job {} attempt {} was not claimed. It may be stale, processing or finished.",
                    reviewJobId,
                    attemptId
            );
            return;
        }

        ReviewJob reviewJob = reviewJobRepository
                .findById(reviewJobId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Review job not found: " + reviewJobId
                        )
                );

        logger.info(
                "Review Job {} successfully claimed. Attempt: {}",
                reviewJobId,
                attemptId
        );

        try {

            // Clear findings from the previous processing attempt.
            reviewFindingRepository.deleteByReviewJobId(reviewJobId);

            Long pullRequestId =
                    reviewJob.getPullRequest().getId();

            List<PullRequestFile> files =
                    pullRequestFileRepository
                            .findByPullRequestId(pullRequestId);

            if (files.isEmpty()) {
                throw new IllegalStateException(
                        "No changed files found for Pull Request: "
                                + pullRequestId
                );
            }

            int reviewedFiles = 0;

            for (PullRequestFile file : files) {

                String patch = file.getPatch();

                if (patch == null || patch.isBlank()) {

                    logger.warn(
                            "Skipping file without patch: {}",
                            file.getFilename()
                    );

                    continue;
                }

                logger.info(
                        "Sending actual PR file to Groq: {}",
                        file.getFilename()
                );

                orchestrationService.reviewAndSave(
                        reviewJobId,
                        file.getFilename(),
                        patch
                );

                reviewedFiles++;
            }

            if (reviewedFiles == 0) {
                throw new IllegalStateException(
                        "No reviewable text diffs found in Pull Request."
                );
            }

            reviewJob.setStatus("COMPLETED");
            reviewJob.setCompletedAt(LocalDateTime.now());
            reviewJob.setErrorMessage(null);

            reviewJobRepository.save(reviewJob);

            logger.info(
                    "Review Job {} is COMPLETED. Files reviewed: {}",
                    reviewJobId,
                    reviewedFiles
            );

        } catch (Exception exception) {

            // Return job to PENDING for Kafka retry.
            // Keep the same attempt ID during retries.
            reviewJob.setStatus("PENDING");
            reviewJob.setStartedAt(null);

            reviewJob.setErrorMessage(
                    exception.getMessage() != null
                            ? exception.getMessage()
                            : "AI review processing failed"
            );

            reviewJobRepository.save(reviewJob);

            logger.error(
                    "Review Job {} processing attempt failed",
                    reviewJobId,
                    exception
            );

            throw new RuntimeException(
                    "AI review failed for job " + reviewJobId,
                    exception
            );
        }
    }

    public int claimPendingJob(
            Long reviewJobId,
            String attemptId,
            LocalDateTime claimTime
    ) {
        return reviewJobRepository.claimPendingJob(
                reviewJobId,
                attemptId,
                claimTime
        );
    }
}
