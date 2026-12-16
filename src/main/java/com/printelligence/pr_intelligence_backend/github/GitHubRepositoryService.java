
package com.printelligence.pr_intelligence_backend.github;

import com.printelligence.pr_intelligence_backend.dto.GitHubRepositoryResponse;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class GitHubRepositoryService {

    private final RestClient restClient;

    public GitHubRepositoryService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader(
                        HttpHeaders.ACCEPT,
                        "application/vnd.github+json"
                )
                .build();
    }

    public List<GitHubRepositoryResponse> getRepositories(
            String accessToken) {

        List<Map<String, Object>> repositories =
                restClient.get()
                        .uri("/user/repos?sort=updated&per_page=100")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + accessToken
                        )
                        .retrieve()
                        .body(
                                new ParameterizedTypeReference<
                                        List<Map<String, Object>>
                                >() {}
                        );

        if (repositories == null) {
            return List.of();
        }

        return repositories.stream()
                .map(repository -> new GitHubRepositoryResponse(
                        ((Number) repository.get("id")).longValue(),
                        (String) repository.get("name"),
                        (String) repository.get("full_name"),
                        (String) repository.get("description"),
                        Boolean.TRUE.equals(repository.get("private")),
                        (String) repository.get("default_branch"),
                        (String) repository.get("html_url")
                ))
                .toList();
    }
}
