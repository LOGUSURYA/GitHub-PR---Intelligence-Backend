
package com.printelligence.pr_intelligence_backend.ai;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class GroqTestService {

    private final RestClient groqRestClient;

    public GroqTestService(RestClient groqRestClient) {
        this.groqRestClient = groqRestClient;
    }

    public String testConnection() {

        Map<String, Object> request = Map.of(
                "model", "openai/gpt-oss-20b",
                "messages", new Object[] {
                        Map.of(
                                "role", "user",
                                "content", "Reply with: Groq connection successful"
                        )
                },
                "temperature", 0.2
        );

        Map response = groqRestClient.post()
                .uri("/chat/completions")
                .body(request)
                .retrieve()
                .body(Map.class);

        return response.toString();
    }
}
