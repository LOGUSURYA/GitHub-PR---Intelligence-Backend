
package com.printelligence.pr_intelligence_backend.kafka;

import com.printelligence.pr_intelligence_backend.entity.ReviewJob;
import com.printelligence.pr_intelligence_backend.repository.ReviewJobRepository;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ReviewJobDeadLetterConsumer {

    private final ReviewJobRepository reviewJobRepository;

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

        Long reviewJobId;

        try {
            reviewJobId = Long.parseLong(message);

        } catch (NumberFormatException exception) {

            System.out.println(
                    "Invalid message in DLT: " + message
            );

            return;
        }

        ReviewJob reviewJob = reviewJobRepository
                .findById(reviewJobId)
                .orElse(null);

        if (reviewJob == null) {
            System.out.println(
                    "Review job not found for DLT message: "
                            + reviewJobId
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

        System.out.println(
                "Review Job " + reviewJobId
                        + " marked FAILED after DLT recovery"
        );
    }
}
