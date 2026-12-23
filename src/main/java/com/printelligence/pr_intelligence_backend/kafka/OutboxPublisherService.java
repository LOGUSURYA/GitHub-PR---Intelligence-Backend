
package com.printelligence.pr_intelligence_backend.kafka;

import com.printelligence.pr_intelligence_backend.entity.OutboxEvent;
import com.printelligence.pr_intelligence_backend.repository.OutboxEventRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Service
public class OutboxPublisherService {

    private static final Logger logger =
            LoggerFactory.getLogger(OutboxPublisherService.class);

    private static final String TOPIC = "pr-review-jobs";

    private static final long LEASE_MINUTES = 2;

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxPublisherService(
            OutboxEventRepository outboxEventRepository,
            KafkaTemplate<String, String> kafkaTemplate
    ) {
        this.outboxEventRepository = outboxEventRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {

        recoverStaleEvents();

        List<OutboxEvent> events =
                outboxEventRepository
                        .findTop50ByStatusOrderByCreatedAtAsc("PENDING");

        for (OutboxEvent event : events) {

            int claimedRows =
                    outboxEventRepository.claimPendingEvent(
                            event.getId(),
                            LocalDateTime.now()
                    );

            if (claimedRows == 0) {
                logger.info(
                        "Outbox event {} was already claimed or published",
                        event.getId()
                );
                continue;
            }

            try {
                kafkaTemplate.send(
                        TOPIC,
                        event.getAggregateId().toString(),
                        event.getPayload()
                ).get();

                markAsPublished(event.getId());

                logger.info(
                        "Outbox event {} published for review job {}",
                        event.getId(),
                        event.getAggregateId()
                );

            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();

                recordFailure(
                        event.getId(),
                        "Publishing interrupted"
                );

                logger.error(
                        "Outbox publishing interrupted for event {}",
                        event.getId(),
                        exception
                );

                return;

            } catch (ExecutionException | RuntimeException exception) {

                recordFailure(
                        event.getId(),
                        exception.getMessage()
                );

                logger.error(
                        "Failed to publish outbox event {}",
                        event.getId(),
                        exception
                );
            }
        }
    }

    private void recoverStaleEvents() {

        LocalDateTime cutoffTime =
                LocalDateTime.now().minusMinutes(LEASE_MINUTES);

        int recoveredCount =
                outboxEventRepository.recoverStaleEvents(cutoffTime);

        if (recoveredCount > 0) {
            logger.warn(
                    "Recovered {} stale outbox events",
                    recoveredCount
            );
        }
    }

    public void markAsPublished(Long eventId) {

        OutboxEvent event = outboxEventRepository.findById(eventId)
                .orElseThrow(() ->
                        new RuntimeException("Outbox event not found")
                );

        event.setStatus("PUBLISHED");
        event.setClaimedAt(null);
        event.setPublishedAt(LocalDateTime.now());
        event.setErrorMessage(null);

        outboxEventRepository.save(event);
    }

    public void recordFailure(Long eventId, String errorMessage) {

        OutboxEvent event = outboxEventRepository.findById(eventId)
                .orElseThrow(() ->
                        new RuntimeException("Outbox event not found")
                );

        event.setStatus("PENDING");
        event.setClaimedAt(null);
        event.setErrorMessage(
                errorMessage != null
                        ? errorMessage
                        : "Unknown Kafka publishing error"
        );

        outboxEventRepository.save(event);
    }
}
