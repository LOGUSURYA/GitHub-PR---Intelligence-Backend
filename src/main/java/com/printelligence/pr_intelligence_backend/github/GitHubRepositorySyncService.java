
package com.printelligence.pr_intelligence_backend.github;

import com.printelligence.pr_intelligence_backend.dto.GitHubRepositoryResponse;
import com.printelligence.pr_intelligence_backend.dto.SavedGitHubRepositoryResponse;
import com.printelligence.pr_intelligence_backend.entity.GitHubRepository;
import com.printelligence.pr_intelligence_backend.entity.User;
import com.printelligence.pr_intelligence_backend.repository.GitHubRepositoryRepository;
import com.printelligence.pr_intelligence_backend.repository.UserRepository;

import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

@Service
public class GitHubRepositorySyncService {

    private final GitHubRepositoryService githubRepositoryService;
    private final GitHubRepositoryRepository repositoryRepository;
    private final UserRepository userRepository;

    public GitHubRepositorySyncService(
            GitHubRepositoryService githubRepositoryService,
            GitHubRepositoryRepository repositoryRepository,
            UserRepository userRepository) {

        this.githubRepositoryService = githubRepositoryService;
        this.repositoryRepository = repositoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public List<GitHubRepositoryResponse> syncRepositories(
            String accessToken, OAuth2User oauthUser) {

        String githubUserId =
                oauthUser.getAttribute("id").toString();

        User user = userRepository.findByGithubUserId(githubUserId)
                .orElseThrow(() ->
                        new RuntimeException("GitHub user not found"));

        // Fetch first. If GitHub API fails, existing availability is untouched.
        List<GitHubRepositoryResponse> githubRepositories =
                githubRepositoryService.getRepositories(accessToken);

        // Mark this user's previously saved repositories unavailable.
        List<GitHubRepository> existingRepositories =
                repositoryRepository.findByUserId(user.getId());

        for (GitHubRepository repository : existingRepositories) {
            repository.setAvailable(false);
        }

        // Update or insert repositories returned by GitHub.
        for (GitHubRepositoryResponse response : githubRepositories) {

            GitHubRepository repository =
                    repositoryRepository
                            .findByGithubRepositoryIdAndUserId(
                                    response.getId(), user.getId())
                            .orElseGet(GitHubRepository::new);

            repository.setGithubRepositoryId(response.getId());
            repository.setName(response.getName());
            repository.setFullName(response.getFullName());
            repository.setDescription(response.getDescription());
            repository.setPrivate(response.isPrivate());
            repository.setDefaultBranch(response.getDefaultBranch());
            repository.setHtmlUrl(response.getHtmlUrl());
            repository.setUser(user);

            // Repository was returned by GitHub, so it is available.
            repository.setAvailable(true);

            // Do not change selected: preserve the user's choice.
            repositoryRepository.save(repository);
        }

        return githubRepositories;
    }

    @Transactional
    public GitHubRepositoryResponse updateRepositorySelection(
            Long githubRepositoryId,
            boolean selected,
            OAuth2User oauthUser) {

        String githubUserId =
                oauthUser.getAttribute("id").toString();

        User user = userRepository.findByGithubUserId(githubUserId)
                .orElseThrow(() ->
                        new RuntimeException("GitHub user not found"));

        GitHubRepository repository =
                repositoryRepository
                        .findByGithubRepositoryIdAndUserId(
                                githubRepositoryId, user.getId())
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Repository not found for this user"
                                ));

        if (!repository.isAvailable() && selected) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Repository is currently unavailable"
            );
        }

        repository.setSelected(selected);

        GitHubRepository savedRepository =
                repositoryRepository.save(repository);

        return new GitHubRepositoryResponse(
                savedRepository.getGithubRepositoryId(),
                savedRepository.getName(),
                savedRepository.getFullName(),
                savedRepository.getDescription(),
                savedRepository.isPrivate(),
                savedRepository.getDefaultBranch(),
                savedRepository.getHtmlUrl()
        );
    }

    @Transactional(readOnly = true)
    public List<SavedGitHubRepositoryResponse> getSavedRepositories(
            OAuth2User oauthUser) {

        String githubUserId =
                oauthUser.getAttribute("id").toString();

        User user = userRepository.findByGithubUserId(githubUserId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "GitHub user not found"
                        ));

        List<GitHubRepository> repositories =
                repositoryRepository.findByUserId(user.getId());

        List<SavedGitHubRepositoryResponse> response = new ArrayList<>();

        for (GitHubRepository repository : repositories) {
            response.add(new SavedGitHubRepositoryResponse(
                    repository.getId(),
                    repository.getGithubRepositoryId(),
                    repository.getName(),
                    repository.getFullName(),
                    repository.getDescription(),
                    repository.isPrivate(),
                    repository.getDefaultBranch(),
                    repository.getHtmlUrl(),
                    repository.isSelected(),
                    repository.isAvailable()
            ));
        }

        return response;
    }
}
