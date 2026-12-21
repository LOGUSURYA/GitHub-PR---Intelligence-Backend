
package com.printelligence.pr_intelligence_backend.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;

@Service
public class KafkaProducerService {

    private static final String TOPIC = "pr-review-jobs";

    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaProducerService(
            KafkaTemplate<String, String> kafkaTemplate
    ) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendReviewJob(Long reviewJobId) {

        String message = reviewJobId.toString();

        try {
            kafkaTemplate.send(
                    TOPIC,
                    reviewJobId.toString(),
                    message
            ).get();

            System.out.println(
                    "Review job " + reviewJobId
                            + " successfully published to Kafka"
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                    "Kafka publishing interrupted for job: "
                            + reviewJobId,
                    exception
            );

        } catch (ExecutionException exception) {

            throw new RuntimeException(
                    "Failed to publish review job to Kafka: "
                            + reviewJobId,
                    exception
            );
        }
    }
}
