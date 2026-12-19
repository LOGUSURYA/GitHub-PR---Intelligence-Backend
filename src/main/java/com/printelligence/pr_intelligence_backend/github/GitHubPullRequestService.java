
package com.printelligence.pr_intelligence_backend.github;

import com.printelligence.pr_intelligence_backend.dto.GitHubPullRequestResponse;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class GitHubPullRequestService {

    private final RestClient restClient;

    public GitHubPullRequestService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.github.com")
                .build();
    }

    public List<GitHubPullRequestResponse> getPullRequests(
            String accessToken,
            String fullRepositoryName) {

        String[] repositoryParts = fullRepositoryName.split("/", 2);

        if (repositoryParts.length != 2 ||
                repositoryParts[0].isBlank() ||
                repositoryParts[1].isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid repository name: " + fullRepositoryName
            );
        }

        String owner = repositoryParts[0];
        String repository = repositoryParts[1];

        return restClient.get()
                .uri(
                        "/repos/{owner}/{repo}/pulls?state=all&sort=updated&direction=desc&per_page=100",
                        owner,
                        repository
                )
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + accessToken
                )
                .header(
                        HttpHeaders.ACCEPT,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .retrieve()
                .body(new ParameterizedTypeReference<
                        List<GitHubPullRequestResponse>>() {});
    }
}
