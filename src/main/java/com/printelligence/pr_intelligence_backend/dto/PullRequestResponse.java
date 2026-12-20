
package com.printelligence.pr_intelligence_backend.dto;

import java.time.LocalDateTime;

public class PullRequestResponse {

    private Long id;
    private Long githubPrId;
    private Integer prNumber;
    private String title;
    private String description;
    private String state;
    private String authorUsername;
    private String sourceBranch;
    private String targetBranch;
    private String htmlUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime mergedAt;
    private Long repositoryId;
    private String repositoryName;

    public PullRequestResponse(
            Long id,
            Long githubPrId,
            Integer prNumber,
            String title,
            String description,
            String state,
            String authorUsername,
            String sourceBranch,
            String targetBranch,
            String htmlUrl,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime mergedAt,
            Long repositoryId,
            String repositoryName
    ) {
        this.id = id;
        this.githubPrId = githubPrId;
        this.prNumber = prNumber;
        this.title = title;
        this.description = description;
        this.state = state;
        this.authorUsername = authorUsername;
        this.sourceBranch = sourceBranch;
        this.targetBranch = targetBranch;
        this.htmlUrl = htmlUrl;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.mergedAt = mergedAt;
        this.repositoryId = repositoryId;
        this.repositoryName = repositoryName;
    }

    public Long getId() { return id; }
    public Long getGithubPrId() { return githubPrId; }
    public Integer getPrNumber() { return prNumber; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getState() { return state; }
    public String getAuthorUsername() { return authorUsername; }
    public String getSourceBranch() { return sourceBranch; }
    public String getTargetBranch() { return targetBranch; }
    public String getHtmlUrl() { return htmlUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getMergedAt() { return mergedAt; }
    public Long getRepositoryId() { return repositoryId; }
    public String getRepositoryName() { return repositoryName; }
}
