
package com.printelligence.pr_intelligence_backend.ai;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.printelligence.pr_intelligence_backend.dto.AIReviewResponse;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class AIReviewService {

    private final RestClient groqRestClient;
    private final AIReviewPromptBuilder promptBuilder;
    private final ObjectMapper objectMapper;

    public AIReviewService(
            RestClient groqRestClient,
            AIReviewPromptBuilder promptBuilder,
            ObjectMapper objectMapper) {

        this.groqRestClient = groqRestClient;
        this.promptBuilder = promptBuilder;
        this.objectMapper = objectMapper;
    }

    public String reviewCode(String filename, String patch) {

        String prompt = promptBuilder.buildPrompt(filename, patch);

        Map<String, Object> request = Map.of(
                "model", "openai/gpt-oss-20b",
                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", prompt
                        )
                ),
                "temperature", 0.2,
                "response_format", Map.of("type", "json_object"),
                "reasoning_format", "hidden"
        );

        Map<?, ?> response = groqRestClient.post()
                .uri("/chat/completions")
                .body(request)
                .retrieve()
                .body(Map.class);

        if (response == null) {
            throw new IllegalStateException(
                    "Groq returned an empty response");
        }

        List<?> choices = (List<?>) response.get("choices");

        if (choices == null || choices.isEmpty()) {
            throw new IllegalStateException(
                    "Groq response contains no choices");
        }

        Map<?, ?> firstChoice = (Map<?, ?>) choices.get(0);
        Map<?, ?> message = (Map<?, ?>) firstChoice.get("message");

        if (message == null || message.get("content") == null) {
            throw new IllegalStateException(
                    "Groq response contains no message content");
        }

        String rawContent = message.get("content").toString();

           System.out.println("========== GROQ RAW RESPONSE ==========");
           System.out.println(rawContent);
           System.out.println("========== END GROQ RESPONSE ==========");

          return rawContent;
    }

     
public AIReviewResponse parseReviewResponse(String rawResponse) {

    try {
        AIReviewResponse parsedResponse = objectMapper.readValue(
                rawResponse,
                AIReviewResponse.class
        );

        System.out.println("========== PARSED GROQ RESPONSE ==========");

        if (parsedResponse.getFindings() == null) {
            System.out.println("Findings list is NULL");
        } else {
            System.out.println(
                    "Parsed findings count: "
                            + parsedResponse.getFindings().size()
            );

            for (AIReviewResponse.Finding finding
                    : parsedResponse.getFindings()) {

                System.out.println(
                        "Finding: " + finding.getTitle()
                );
            }
        }

        System.out.println("========== END PARSED RESPONSE ==========");

        return parsedResponse;

    } catch (JacksonException exception) {
        throw new IllegalStateException(
                "Failed to parse Groq AI review JSON",
                exception
        );
    }
}

}
