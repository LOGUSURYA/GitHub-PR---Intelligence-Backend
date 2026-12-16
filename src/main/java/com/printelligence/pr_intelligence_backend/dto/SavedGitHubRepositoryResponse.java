
package com.printelligence.pr_intelligence_backend.dto;

public class SavedGitHubRepositoryResponse {

    private Long id;
    private Long githubRepositoryId;
    private String name;
    private String fullName;
    private String description;
    private boolean isPrivate;
    private String defaultBranch;
    private String htmlUrl;
    private boolean selected;
    private boolean available;

    public SavedGitHubRepositoryResponse(
            Long id,
            Long githubRepositoryId,
            String name,
            String fullName,
            String description,
            boolean isPrivate,
            String defaultBranch,
            String htmlUrl,
            boolean selected,
            boolean available) {

        this.id = id;
        this.githubRepositoryId = githubRepositoryId;
        this.name = name;
        this.fullName = fullName;
        this.description = description;
        this.isPrivate = isPrivate;
        this.defaultBranch = defaultBranch;
        this.htmlUrl = htmlUrl;
        this.selected = selected;
        this.available = available;
    }

    public Long getId() {
        return id;
    }

    public Long getGithubRepositoryId() {
        return githubRepositoryId;
    }

    public String getName() {
        return name;
    }

    public String getFullName() {
        return fullName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public String getDefaultBranch() {
        return defaultBranch;
    }

    public String getHtmlUrl() {
        return htmlUrl;
    }

    public boolean isSelected() {
        return selected;
    }

    public boolean isAvailable() {
        return available;
    }
}
