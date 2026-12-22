
package com.printelligence.pr_intelligence_backend.review;

import com.printelligence.pr_intelligence_backend.entity.PullRequest;
import com.printelligence.pr_intelligence_backend.entity.ReviewJob;
import com.printelligence.pr_intelligence_backend.kafka.KafkaProducerService;
import com.printelligence.pr_intelligence_backend.repository.PullRequestRepository;
import com.printelligence.pr_intelligence_backend.repository.ReviewJobRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class ReviewJobService {

    private static final int MAX_RETRIES = 3;

    private final ReviewJobRepository reviewJobRepository;
    private final PullRequestRepository pullRequestRepository;
    private final KafkaProducerService kafkaProducerService;

    public ReviewJobService(
            ReviewJobRepository reviewJobRepository,
            PullRequestRepository pullRequestRepository,
            KafkaProducerService kafkaProducerService
    ) {
        this.reviewJobRepository = reviewJobRepository;
        this.pullRequestRepository = pullRequestRepository;
        this.kafkaProducerService = kafkaProducerService;
    }

    @Transactional
    public ReviewJob createReviewJob(Long pullRequestId) {

        PullRequest pullRequest = pullRequestRepository
                .findById(pullRequestId)
                .orElseThrow(() ->
                        new RuntimeException("Pull request not found")
                );

        ReviewJob reviewJob = new ReviewJob();
        reviewJob.setPullRequest(pullRequest);
        reviewJob.setStatus("PENDING");

        ReviewJob savedJob = reviewJobRepository.save(reviewJob);

        publishAfterCommit(savedJob.getId());

        return savedJob;
    }

    @Transactional
    public ReviewJob retryReviewJob(Long reviewJobId) {

        ReviewJob reviewJob = reviewJobRepository
                .findById(reviewJobId)
                .orElseThrow(() ->
                        new RuntimeException("Review job not found")
                );

        if (!"FAILED".equals(reviewJob.getStatus())) {
            throw new IllegalStateException(
                    "Only FAILED review jobs can be retried"
            );
        }

        int currentRetryCount = reviewJob.getRetryCount() == null
                ? 0
                : reviewJob.getRetryCount();

        if (currentRetryCount >= MAX_RETRIES) {
            throw new IllegalStateException(
                    "Maximum retry limit reached"
            );
        }

        reviewJob.setRetryCount(currentRetryCount + 1);
        reviewJob.setStatus("PENDING");
        reviewJob.setStartedAt(null);
        reviewJob.setCompletedAt(null);
        reviewJob.setErrorMessage(null);

        ReviewJob savedJob = reviewJobRepository.save(reviewJob);

        publishAfterCommit(savedJob.getId());

        return savedJob;
    }

    private void publishAfterCommit(Long reviewJobId) {

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        kafkaProducerService.sendReviewJob(reviewJobId);

                    }
                }
        );
    }
}
