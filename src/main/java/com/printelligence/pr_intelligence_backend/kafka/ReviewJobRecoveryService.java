
package com.printelligence.pr_intelligence_backend.kafka;

import com.printelligence.pr_intelligence_backend.entity.OutboxEvent;
import com.printelligence.pr_intelligence_backend.entity.ReviewJob;
import com.printelligence.pr_intelligence_backend.repository.OutboxEventRepository;
import com.printelligence.pr_intelligence_backend.repository.ReviewJobRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ReviewJobRecoveryService {

    private static final Logger logger =
            LoggerFactory.getLogger(ReviewJobRecoveryService.class);

    private static final long TIMEOUT_MINUTES = 10;

    private final ReviewJobRepository reviewJobRepository;
    private final OutboxEventRepository outboxEventRepository;

    public ReviewJobRecoveryService(
            ReviewJobRepository reviewJobRepository,
            OutboxEventRepository outboxEventRepository
    ) {
        this.reviewJobRepository = reviewJobRepository;
        this.outboxEventRepository = outboxEventRepository;
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void recoverStaleJobs() {

        LocalDateTime cutoffTime =
                LocalDateTime.now().minusMinutes(TIMEOUT_MINUTES);

        List<ReviewJob> staleJobs =
                reviewJobRepository.findStaleProcessingJobs(cutoffTime);

        for (ReviewJob job : staleJobs) {

            // Generate a fresh ID for this recovery attempt.
            String newAttemptId = UUID.randomUUID().toString();

            job.setCurrentAttemptId(newAttemptId);
            job.setStatus("PENDING");
            job.setStartedAt(null);
            job.setCompletedAt(null);
            job.setErrorMessage(
                    "Recovered after processing timeout"
            );

            OutboxEvent event = new OutboxEvent();
            event.setAggregateType("ReviewJob");
            event.setAggregateId(job.getId());
            event.setEventType("REVIEW_JOB_CREATED");

            // Format: reviewJobId:attemptId
            event.setPayload(
                    job.getId() + ":" + newAttemptId
            );

            event.setStatus("PENDING");

            outboxEventRepository.save(event);

            logger.warn(
                    "Recovered stale Review Job {} with new attempt {} and created outbox event",
                    job.getId(),
                    newAttemptId
            );
        }

        if (!staleJobs.isEmpty()) {
            reviewJobRepository.saveAll(staleJobs);
        }
    }
}
