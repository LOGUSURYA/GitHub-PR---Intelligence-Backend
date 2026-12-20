
package com.printelligence.pr_intelligence_backend.github;

import com.printelligence.pr_intelligence_backend.dto.GitHubPullRequestFileResponse;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Service
public class GitHubPullRequestFileService {

    private final RestClient restClient;

    public GitHubPullRequestFileService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.github.com")
                .build();
    }

    public List<GitHubPullRequestFileResponse> getPullRequestFiles(
            String accessToken,
            String fullRepositoryName,
            Integer pullRequestNumber
    ) {

        String[] parts = fullRepositoryName.split("/", 2);

        if (parts.length != 2) {
            throw new IllegalArgumentException(
                    "Invalid repository name: " + fullRepositoryName
            );
        }

        String owner = parts[0];
        String repo = parts[1];

        List<GitHubPullRequestFileResponse> allFiles =
                new ArrayList<>();

        int page = 1;

        while (true) {

            final int currentPage = page;

            List<GitHubPullRequestFileResponse> currentFiles =
                    restClient.get()
                            .uri(uriBuilder -> uriBuilder
                                    .path("/repos/{owner}/{repo}/pulls/{pullNumber}/files")
                                    .queryParam("per_page", 100)
                                    .queryParam("page", currentPage)
                                    .build(owner, repo, pullRequestNumber))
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
                                    List<GitHubPullRequestFileResponse>>() {});

            if (currentFiles == null || currentFiles.isEmpty()) {
                break;
            }

            allFiles.addAll(currentFiles);

            page++;
        }

        return allFiles;
    }
}
