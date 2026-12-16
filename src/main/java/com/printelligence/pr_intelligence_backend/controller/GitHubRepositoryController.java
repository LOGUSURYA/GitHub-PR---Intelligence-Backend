
package com.printelligence.pr_intelligence_backend.controller;

import com.printelligence.pr_intelligence_backend.dto.GitHubRepositoryResponse;
import com.printelligence.pr_intelligence_backend.github.GitHubRepositoryService;
import com.printelligence.pr_intelligence_backend.github.GitHubRepositorySyncService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.user.OAuth2User;
import com.printelligence.pr_intelligence_backend.dto.SavedGitHubRepositoryResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/github")
public class GitHubRepositoryController {

    private final GitHubRepositoryService repositoryService;
    private final GitHubRepositorySyncService syncService;

    public GitHubRepositoryController(
            GitHubRepositoryService repositoryService,
            GitHubRepositorySyncService syncService) {

        this.repositoryService = repositoryService;
        this.syncService = syncService;
    }

    // Get repositories directly from GitHub
    @GetMapping("/repositories")
    public List<GitHubRepositoryResponse> getRepositories(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        return repositoryService.getRepositories(accessToken);
    }

    // Synchronize GitHub repositories with MySQL
    @PostMapping("/repositories/sync")
    public List<GitHubRepositoryResponse> syncRepositories(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @AuthenticationPrincipal OAuth2User oauthUser) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        return syncService.syncRepositories(accessToken, oauthUser);
    }

    // Select or deselect a repository
    @PutMapping("/repositories/{repositoryId}/selection")
    public Map<String, Object> updateRepositorySelection(
            @PathVariable Long repositoryId,
            @RequestParam boolean selected,
            @AuthenticationPrincipal OAuth2User oauthUser) {

        GitHubRepositoryResponse repository =
                syncService.updateRepositorySelection(
                        repositoryId,
                        selected,
                        oauthUser
                );

        return Map.of(
                "repositoryId", repository.getId(),
                "repositoryName", repository.getFullName(),
                "selected", selected,
                "message", selected
                        ? "Repository selected successfully"
                        : "Repository deselected successfully"
        );
    }
    // Get saved repositories belonging to the logged-in user
@GetMapping("/repositories/saved")
public List<SavedGitHubRepositoryResponse> getSavedRepositories(
        @AuthenticationPrincipal OAuth2User oauthUser) {

    return syncService.getSavedRepositories(oauthUser);
}
}
