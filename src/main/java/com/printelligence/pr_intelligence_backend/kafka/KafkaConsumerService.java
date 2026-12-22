
package com.printelligence.pr_intelligence_backend.kafka;

import com.printelligence.pr_intelligence_backend.entity.PullRequestFile;
import com.printelligence.pr_intelligence_backend.entity.ReviewJob;
import com.printelligence.pr_intelligence_backend.repository.PullRequestFileRepository;
import com.printelligence.pr_intelligence_backend.repository.ReviewJobRepository;
import com.printelligence.pr_intelligence_backend.ai.AIReviewOrchestrationService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class KafkaConsumerService {

    private final ReviewJobRepository reviewJobRepository;
    private final PullRequestFileRepository pullRequestFileRepository;
    private final AIReviewOrchestrationService orchestrationService;

    public KafkaConsumerService(
            ReviewJobRepository reviewJobRepository,
            PullRequestFileRepository pullRequestFileRepository,
            AIReviewOrchestrationService orchestrationService) {

        this.reviewJobRepository = reviewJobRepository;
        this.pullRequestFileRepository = pullRequestFileRepository;
        this.orchestrationService = orchestrationService;
    }

    @KafkaListener(
            topics = "pr-review-jobs",
            groupId = "pr-review-consumer-group"
    )
    public void consumeReviewJob(String message) {

        Long reviewJobId = Long.parseLong(message);

        ReviewJob reviewJob = reviewJobRepository
                .findById(reviewJobId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Review job not found: " + reviewJobId
                        )
                );

        // Ignore duplicate messages for jobs that are not pending.
        if (!"PENDING".equals(reviewJob.getStatus())) {

            System.out.println(
                    "Review Job " + reviewJobId
                            + " skipped. Current status: "
                            + reviewJob.getStatus()
            );

            return;
        }

        try {

            reviewJob.setStatus("PROCESSING");
            reviewJob.setStartedAt(LocalDateTime.now());
            reviewJob.setCompletedAt(null);
            reviewJob.setErrorMessage(null);

            reviewJobRepository.save(reviewJob);

            System.out.println(
                    "Review Job " + reviewJobId + " is PROCESSING"
            );

            // Fetch the actual Pull Request ID.
            Long pullRequestId =
                    reviewJob.getPullRequest().getId();

            // Fetch actual changed files from MySQL.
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

                // Skip files without an available text diff.
                if (patch == null || patch.isBlank()) {

                    System.out.println(
                            "Skipping file without patch: "
                                    + file.getFilename()
                    );

                    continue;
                }

                System.out.println(
                        "Sending actual PR file to Groq: "
                                + file.getFilename()
                );

                // Send actual GitHub diff to Groq and save findings.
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

            System.out.println(
                    "Review Job " + reviewJobId
                            + " is COMPLETED. Files reviewed: "
                            + reviewedFiles
            );

        } catch (Exception exception) {

            reviewJob.setStatus("FAILED");
            reviewJob.setCompletedAt(LocalDateTime.now());
            reviewJob.setErrorMessage(
                    exception.getMessage() != null
                            ? exception.getMessage()
                            : "AI review processing failed"
            );

            reviewJobRepository.save(reviewJob);

            System.err.println(
                    "Review Job " + reviewJobId
                            + " failed: " + exception.getMessage()
            );

            throw new RuntimeException(
                    "AI review failed for job " + reviewJobId,
                    exception
            );
        }
    }
}
