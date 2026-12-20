
package com.printelligence.pr_intelligence_backend.controller;

import com.printelligence.pr_intelligence_backend.pullrequest.PullRequestSyncService;
import com.printelligence.pr_intelligence_backend.entity.PullRequest;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.user.OAuth2User;
import com.printelligence.pr_intelligence_backend.dto.PullRequestResponse;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/github/pull-requests")
public class PullRequestController {

    private final PullRequestSyncService pullRequestSyncService;

    public PullRequestController(
            PullRequestSyncService pullRequestSyncService) {
        this.pullRequestSyncService = pullRequestSyncService;
    }

    @PostMapping("/sync")
    public Map<String, Object> syncPullRequests(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @AuthenticationPrincipal OAuth2User oauthUser) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        int syncedCount =
                pullRequestSyncService.syncPullRequests(
                        accessToken,
                        oauthUser
                );

        return Map.of(
                "message", "Pull Requests synchronized successfully",
                "syncedCount", syncedCount
        );
    }

  

@GetMapping
public List<PullRequestResponse> getPullRequests(
        @RequestParam(required = false) Long repositoryId,
        @AuthenticationPrincipal OAuth2User oauthUser
) {

    if (repositoryId != null) {
        return pullRequestSyncService.getPullRequestsByRepository(
                repositoryId,
                oauthUser
        );
    }

    return pullRequestSyncService.getSavedPullRequests(oauthUser);
}


}
