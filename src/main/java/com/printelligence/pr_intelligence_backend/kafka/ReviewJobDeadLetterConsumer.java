
package com.printelligence.pr_intelligence_backend.kafka;

import com.printelligence.pr_intelligence_backend.entity.ReviewJob;
import com.printelligence.pr_intelligence_backend.repository.ReviewJobRepository;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ReviewJobDeadLetterConsumer {

    private final ReviewJobRepository reviewJobRepository;

    private static final Logger logger =
            LoggerFactory.getLogger(ReviewJobDeadLetterConsumer.class);

    public ReviewJobDeadLetterConsumer(
            ReviewJobRepository reviewJobRepository
    ) {
        this.reviewJobRepository = reviewJobRepository;
    }

    @KafkaListener(
            topics = "pr-review-jobs-dlt",
            groupId = "pr-review-dlt-consumer-group"
    )
    @Transactional
    public void consumeDeadLetter(String message) {

        if (message == null || !message.contains(":")) {
            logger.warn(
                    "Ignoring legacy or invalid DLT message: {}",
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
                    "Invalid DLT message: {}",
                    message
            );

            return;
        }

        ReviewJob reviewJob = reviewJobRepository
                .findById(reviewJobId)
                .orElse(null);

        if (reviewJob == null) {
            logger.warn(
                    "Review Job {} not found for DLT message",
                    reviewJobId
            );
            return;
        }

        // Ignore DLT messages belonging to an older attempt.
        if (!attemptId.equals(reviewJob.getCurrentAttemptId())) {

            logger.warn(
                    "Ignoring stale DLT message for Review Job {}. Message attempt: {}, Current attempt: {}",
                    reviewJobId,
                    attemptId,
                    reviewJob.getCurrentAttemptId()
            );

            return;
        }

        // Never overwrite a completed job.
        if ("COMPLETED".equals(reviewJob.getStatus())) {

            logger.info(
                    "Ignoring DLT message for already completed Review Job {}",
                    reviewJobId
            );

            return;
        }

        reviewJob.setStatus("FAILED");
        reviewJob.setCompletedAt(LocalDateTime.now());
        reviewJob.setErrorMessage(
                "Maximum Kafka processing attempts exhausted. "
                        + "Message moved to Dead Letter Topic."
        );

        reviewJobRepository.save(reviewJob);

        logger.error(
                "Review Job {} attempt {} marked FAILED after DLT recovery",
                reviewJobId,
                attemptId
        );
    }
}
