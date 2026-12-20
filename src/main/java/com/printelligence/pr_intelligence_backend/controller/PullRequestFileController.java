
package com.printelligence.pr_intelligence_backend.controller;

import com.printelligence.pr_intelligence_backend.dto.PullRequestFileResponse;
import com.printelligence.pr_intelligence_backend.entity.PullRequest;
import com.printelligence.pr_intelligence_backend.entity.PullRequestFile;
import com.printelligence.pr_intelligence_backend.entity.User;
import com.printelligence.pr_intelligence_backend.pullrequest.PullRequestFileSyncService;
import com.printelligence.pr_intelligence_backend.repository.PullRequestFileRepository;
import com.printelligence.pr_intelligence_backend.repository.PullRequestRepository;
import com.printelligence.pr_intelligence_backend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/github/pull-request-files")
public class PullRequestFileController {

    private final PullRequestFileSyncService pullRequestFileSyncService;
    private final PullRequestRepository pullRequestRepository;
    private final PullRequestFileRepository pullRequestFileRepository;
    private final UserRepository userRepository;

    public PullRequestFileController(
            PullRequestFileSyncService pullRequestFileSyncService,
            PullRequestRepository pullRequestRepository,
            PullRequestFileRepository pullRequestFileRepository,
            UserRepository userRepository
    ) {
        this.pullRequestFileSyncService = pullRequestFileSyncService;
        this.pullRequestRepository = pullRequestRepository;
        this.pullRequestFileRepository = pullRequestFileRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/{pullRequestId}/sync")
    public ResponseEntity<?> syncPullRequestFiles(
            @PathVariable Long pullRequestId,
            @AuthenticationPrincipal OAuth2User oauthUser,
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient
    ) {

        User user = userRepository.findByGithubUserId(
                oauthUser.getAttribute("id").toString()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        );

        PullRequest pullRequest = pullRequestRepository
                .findById(pullRequestId)
                .orElse(null);

        if (pullRequest == null ||
                !pullRequest.getRepository()
                        .getUser()
                        .getId()
                        .equals(user.getId())) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Pull request not found"));
        }

        int syncedCount =
                pullRequestFileSyncService.syncPullRequestFiles(
                        authorizedClient.getAccessToken().getTokenValue(),
                        pullRequestId
                );

        return ResponseEntity.ok(Map.of(
                "message", "Pull request files synchronized successfully",
                "syncedCount", syncedCount
        ));
    }

    @GetMapping("/{pullRequestId}")
    public ResponseEntity<?> getPullRequestFiles(
            @PathVariable Long pullRequestId,
            @AuthenticationPrincipal OAuth2User oauthUser
    ) {

        User user = userRepository.findByGithubUserId(
                oauthUser.getAttribute("id").toString()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        );

        PullRequest pullRequest = pullRequestRepository
                .findById(pullRequestId)
                .orElse(null);

        if (pullRequest == null ||
                !pullRequest.getRepository()
                        .getUser()
                        .getId()
                        .equals(user.getId())) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Pull request not found"));
        }

        List<PullRequestFileResponse> files =
                pullRequestFileRepository.findByPullRequestId(pullRequestId)
                        .stream()
                        .map(this::convertToResponse)
                        .toList();

        return ResponseEntity.ok(files);
    }

    private PullRequestFileResponse convertToResponse(PullRequestFile file) {

        PullRequestFileResponse response = new PullRequestFileResponse();

        response.setId(file.getId());
        response.setGithubFileSha(file.getGithubFileSha());
        response.setFilename(file.getFilename());
        response.setStatus(file.getStatus());
        response.setAdditions(file.getAdditions());
        response.setDeletions(file.getDeletions());
        response.setChanges(file.getChanges());
        response.setPatch(file.getPatch());
        response.setBlobUrl(file.getBlobUrl());
        response.setRawUrl(file.getRawUrl());
        response.setContentsUrl(file.getContentsUrl());
        response.setPullRequestId(file.getPullRequest().getId());

        return response;
    }
}
