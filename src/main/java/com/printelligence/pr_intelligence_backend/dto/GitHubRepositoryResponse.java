
package com.printelligence.pr_intelligence_backend.dto;

public class GitHubRepositoryResponse {

    private Long id;
    private String name;
    private String fullName;
    private String description;
    private boolean isPrivate;
    private String defaultBranch;
    private String htmlUrl;

    public GitHubRepositoryResponse(
            Long id,
            String name,
            String fullName,
            String description,
            boolean isPrivate,
            String defaultBranch,
            String htmlUrl) {

        this.id = id;
        this.name = name;
        this.fullName = fullName;
        this.description = description;
        this.isPrivate = isPrivate;
        this.defaultBranch = defaultBranch;
        this.htmlUrl = htmlUrl;
    }

    public Long getId() {
        return id;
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
}
