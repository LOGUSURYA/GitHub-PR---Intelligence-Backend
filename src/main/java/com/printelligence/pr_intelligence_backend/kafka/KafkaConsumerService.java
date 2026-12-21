
package com.printelligence.pr_intelligence_backend.kafka;

import com.printelligence.pr_intelligence_backend.entity.ReviewJob;
import com.printelligence.pr_intelligence_backend.repository.ReviewJobRepository;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class KafkaConsumerService {

    private final ReviewJobRepository reviewJobRepository;

    public KafkaConsumerService(
            ReviewJobRepository reviewJobRepository
    ) {
        this.reviewJobRepository = reviewJobRepository;
    }

    @KafkaListener(
            topics = "pr-review-jobs",
            groupId = "pr-review-consumer-group"
    )
    @Transactional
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

        reviewJob.setStatus("PROCESSING");
        reviewJob.setStartedAt(LocalDateTime.now());
        reviewJobRepository.save(reviewJob);

        System.out.println(
                "Review Job " + reviewJobId + " is PROCESSING"
        );

        // Temporary simulated processing.
        // Actual AI review will be integrated in Phase 8.

        reviewJob.setStatus("COMPLETED");
        reviewJob.setCompletedAt(LocalDateTime.now());
        reviewJob.setErrorMessage(null);

        reviewJobRepository.save(reviewJob);

        System.out.println(
                "Review Job " + reviewJobId + " is COMPLETED"
        );
    }
}
