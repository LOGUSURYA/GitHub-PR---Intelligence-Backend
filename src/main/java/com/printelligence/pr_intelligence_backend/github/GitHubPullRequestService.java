
package com.printelligence.pr_intelligence_backend.github;

import com.printelligence.pr_intelligence_backend.dto.GitHubPullRequestResponse;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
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
            String fullRepositoryName
    ) {

        String[] parts = fullRepositoryName.split("/", 2);

        if (parts.length != 2) {
            throw new IllegalArgumentException(
                    "Invalid repository name: " + fullRepositoryName
            );
        }

        String owner = parts[0];
        String repo = parts[1];

        List<GitHubPullRequestResponse> allPullRequests =
                new ArrayList<>();

        int page = 1;

        while (true) {
            final int currentPageNumber = page;
            List<GitHubPullRequestResponse> currentPage =
                    restClient.get()
                            .uri(uriBuilder -> uriBuilder
                                    .path("/repos/{owner}/{repo}/pulls")
                                    .queryParam("state", "all")
                                    .queryParam("sort", "updated")
                                    .queryParam("direction", "desc")
                                    .queryParam("per_page", 100)
                                    .queryParam("page",currentPageNumber)
                                    .build(owner, repo))
                            .header(
                                    HttpHeaders.AUTHORIZATION,
                                    "Bearer " + accessToken
                            )
                            .header(
                                    HttpHeaders.ACCEPT,
                                    "application/vnd.github+json"
                            )
                            .retrieve()
                            .body(new ParameterizedTypeReference<
                                    List<GitHubPullRequestResponse>>() {});

            if (currentPage == null || currentPage.isEmpty()) {
                break;
            }

            allPullRequests.addAll(currentPage);

            page++;
        }

        return allPullRequests;
    }
}
