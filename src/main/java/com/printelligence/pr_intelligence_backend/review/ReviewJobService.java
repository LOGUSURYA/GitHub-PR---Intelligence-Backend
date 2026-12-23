
package com.printelligence.pr_intelligence_backend.review;

import com.printelligence.pr_intelligence_backend.entity.OutboxEvent;
import com.printelligence.pr_intelligence_backend.entity.PullRequest;
import com.printelligence.pr_intelligence_backend.entity.ReviewJob;
import com.printelligence.pr_intelligence_backend.repository.OutboxEventRepository;
import com.printelligence.pr_intelligence_backend.repository.PullRequestRepository;
import com.printelligence.pr_intelligence_backend.repository.ReviewJobRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ReviewJobService {

    private static final int MAX_RETRIES = 3;

    private final ReviewJobRepository reviewJobRepository;
    private final PullRequestRepository pullRequestRepository;
    private final OutboxEventRepository outboxEventRepository;

    public ReviewJobService(
            ReviewJobRepository reviewJobRepository,
            PullRequestRepository pullRequestRepository,
            OutboxEventRepository outboxEventRepository
    ) {
        this.reviewJobRepository = reviewJobRepository;
        this.pullRequestRepository = pullRequestRepository;
        this.outboxEventRepository = outboxEventRepository;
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
        reviewJob.setCurrentAttemptId(UUID.randomUUID().toString());

        ReviewJob savedJob = reviewJobRepository.save(reviewJob);

        createOutboxEvent(savedJob);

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
        reviewJob.setCurrentAttemptId(UUID.randomUUID().toString());

        ReviewJob savedJob = reviewJobRepository.save(reviewJob);

        createOutboxEvent(savedJob);

        return savedJob;
    }

    private void createOutboxEvent(ReviewJob reviewJob) {

        OutboxEvent event = new OutboxEvent();

        event.setAggregateType("ReviewJob");
        event.setAggregateId(reviewJob.getId());
        event.setEventType("REVIEW_JOB_CREATED");
        event.setPayload(
                reviewJob.getId() + ":" + reviewJob.getCurrentAttemptId()
        );
        event.setStatus("PENDING");

        outboxEventRepository.save(event);
    }
}
