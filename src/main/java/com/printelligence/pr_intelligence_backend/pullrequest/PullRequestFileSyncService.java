
package com.printelligence.pr_intelligence_backend.pullrequest;

import com.printelligence.pr_intelligence_backend.dto.GitHubPullRequestFileResponse;
import com.printelligence.pr_intelligence_backend.entity.PullRequest;
import com.printelligence.pr_intelligence_backend.entity.PullRequestFile;
import com.printelligence.pr_intelligence_backend.github.GitHubPullRequestFileService;
import com.printelligence.pr_intelligence_backend.repository.PullRequestFileRepository;
import com.printelligence.pr_intelligence_backend.repository.PullRequestRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PullRequestFileSyncService {

    private final GitHubPullRequestFileService gitHubPullRequestFileService;
    private final PullRequestFileRepository pullRequestFileRepository;
    private final PullRequestRepository pullRequestRepository;

    public PullRequestFileSyncService(
            GitHubPullRequestFileService gitHubPullRequestFileService,
            PullRequestFileRepository pullRequestFileRepository,
            PullRequestRepository pullRequestRepository
    ) {
        this.gitHubPullRequestFileService = gitHubPullRequestFileService;
        this.pullRequestFileRepository = pullRequestFileRepository;
        this.pullRequestRepository = pullRequestRepository;
    }

    @Transactional
    public int syncPullRequestFiles(
            String accessToken,
            Long pullRequestId
    ) {

        PullRequest pullRequest = pullRequestRepository
                .findById(pullRequestId)
                .orElseThrow(() ->
                        new RuntimeException("Pull request not found")
                );

        String fullRepositoryName =
                pullRequest.getRepository().getFullName();

        List<GitHubPullRequestFileResponse> githubFiles =
                gitHubPullRequestFileService.getPullRequestFiles(
                        accessToken,
                        fullRepositoryName,
                        pullRequest.getPrNumber()
                );

        pullRequestFileRepository.deleteByPullRequestId(
                pullRequestId
        );

        for (GitHubPullRequestFileResponse githubFile : githubFiles) {

            PullRequestFile file = new PullRequestFile();

            file.setGithubFileSha(githubFile.getSha());
            file.setFilename(githubFile.getFilename());
            file.setStatus(githubFile.getStatus());
            file.setAdditions(githubFile.getAdditions());
            file.setDeletions(githubFile.getDeletions());
            file.setChanges(githubFile.getChanges());
            file.setPatch(githubFile.getPatch());
            file.setBlobUrl(githubFile.getBlobUrl());
            file.setRawUrl(githubFile.getRawUrl());
            file.setContentsUrl(githubFile.getContentsUrl());

            file.setPullRequest(pullRequest);

            pullRequestFileRepository.save(file);
        }

        return githubFiles.size();
    }
}
