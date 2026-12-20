
package com.printelligence.pr_intelligence_backend.pullrequest;

import com.printelligence.pr_intelligence_backend.dto.GitHubPullRequestResponse;
import com.printelligence.pr_intelligence_backend.entity.GitHubRepository;
import com.printelligence.pr_intelligence_backend.entity.PullRequest;
import com.printelligence.pr_intelligence_backend.entity.User;
import com.printelligence.pr_intelligence_backend.github.GitHubPullRequestService;
import com.printelligence.pr_intelligence_backend.repository.GitHubRepositoryRepository;
import com.printelligence.pr_intelligence_backend.repository.PullRequestRepository;
import com.printelligence.pr_intelligence_backend.repository.UserRepository;

import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.printelligence.pr_intelligence_backend.dto.PullRequestResponse;

import java.time.OffsetDateTime;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PullRequestSyncService {

    private final GitHubPullRequestService githubPullRequestService;
    private final GitHubRepositoryRepository githubRepositoryRepository;
    private final PullRequestRepository pullRequestRepository;
    private final UserRepository userRepository;

    public PullRequestSyncService(
            GitHubPullRequestService githubPullRequestService,
            GitHubRepositoryRepository githubRepositoryRepository,
            PullRequestRepository pullRequestRepository,
            UserRepository userRepository) {

        this.githubPullRequestService = githubPullRequestService;
        this.githubRepositoryRepository = githubRepositoryRepository;
        this.pullRequestRepository = pullRequestRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public int syncPullRequests(
            String accessToken,
            OAuth2User oauthUser) {

        String githubUserId =
                oauthUser.getAttribute("id").toString();

        User user = userRepository.findByGithubUserId(githubUserId)
                .orElseThrow(() ->
                        new RuntimeException("GitHub user not found"));

        List<GitHubRepository> selectedRepositories =
                githubRepositoryRepository.findByUserIdAndSelectedTrue(
                        user.getId());

        int syncedCount = 0;

        for (GitHubRepository repository : selectedRepositories) {

            if (!repository.isAvailable()) {
                continue;
            }

            List<GitHubPullRequestResponse> githubPullRequests =
                    githubPullRequestService.getPullRequests(
                            accessToken,
                            repository.getFullName()
                    );

            for (GitHubPullRequestResponse response : githubPullRequests) {

                PullRequest pullRequest =
                        pullRequestRepository
                                .findByGithubPrIdAndRepositoryId(
                                        response.getId(),
                                        repository.getId()
                                )
                                .orElseGet(PullRequest::new);

                pullRequest.setGithubPrId(response.getId());
                pullRequest.setPrNumber(response.getNumber());
                pullRequest.setTitle(response.getTitle());
                pullRequest.setDescription(response.getBody());
                LocalDateTime mergeTime = parseDate(response.getMergedAt());

               pullRequest.setMergedAt(mergeTime);

               if (mergeTime != null) {
                    pullRequest.setState("merged");
               } else {
                   pullRequest.setState(response.getState());
               }

                if (response.getUser() != null) {
                    pullRequest.setAuthorUsername(
                            response.getUser().getLogin());
                }

                if (response.getHead() != null) {
                    pullRequest.setSourceBranch(
                            response.getHead().getRef());
                }

                if (response.getBase() != null) {
                    pullRequest.setTargetBranch(
                            response.getBase().getRef());
                }

                pullRequest.setHtmlUrl(response.getHtmlUrl());
                pullRequest.setCreatedAt(parseDate(response.getCreatedAt()));
                pullRequest.setUpdatedAt(parseDate(response.getUpdatedAt()));
                pullRequest.setRepository(repository);

                pullRequestRepository.save(pullRequest);

                syncedCount++;
            }
        }

        return syncedCount;
    }

    private LocalDateTime parseDate(String date) {
        if (date == null) {
            return null;
        }

        return OffsetDateTime.parse(date).toLocalDateTime();
    }

@Transactional(readOnly = true)
public List<PullRequestResponse> getSavedPullRequests(OAuth2User oauthUser) {

    User user = userRepository.findByGithubUserId(
            oauthUser.getAttribute("id").toString()
    ).orElseThrow(() ->
            new RuntimeException("User not found")
    );

    return pullRequestRepository
            .findByRepository_User_Id(user.getId())
            .stream()
            .map(this::convertToResponse)
            .toList();
}


@Transactional(readOnly = true)
public List<PullRequestResponse> getPullRequestsByRepository(
        Long repositoryId,
        OAuth2User oauthUser
) {

    User user = userRepository.findByGithubUserId(
            oauthUser.getAttribute("id").toString()
    ).orElseThrow(() ->
            new RuntimeException("User not found")
    );

    return pullRequestRepository
            .findByRepository_IdAndRepository_User_Id(
                    repositoryId,
                    user.getId()
            )
            .stream()
            .map(this::convertToResponse)
            .toList();
}


private PullRequestResponse convertToResponse(PullRequest pullRequest) {

    return new PullRequestResponse(
            pullRequest.getId(),
            pullRequest.getGithubPrId(),
            pullRequest.getPrNumber(),
            pullRequest.getTitle(),
            pullRequest.getDescription(),
            pullRequest.getState(),
            pullRequest.getAuthorUsername(),
            pullRequest.getSourceBranch(),
            pullRequest.getTargetBranch(),
            pullRequest.getHtmlUrl(),
            pullRequest.getCreatedAt(),
            pullRequest.getUpdatedAt(),
            pullRequest.getMergedAt(),
            pullRequest.getRepository().getId(),
            pullRequest.getRepository().getName()
    );
}


}
