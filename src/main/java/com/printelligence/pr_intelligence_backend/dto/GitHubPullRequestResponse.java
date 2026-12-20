
package com.printelligence.pr_intelligence_backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GitHubPullRequestResponse {

    private Long id;
    private Integer number;
    private String title;
    private String body;
    private String state;

    private UserInfo user;
    private BranchInfo head;
    private BranchInfo base;

    @JsonProperty("html_url")
    private String htmlUrl;

    @JsonProperty("created_at")
    private String createdAt;

    @JsonProperty("updated_at")
    private String updatedAt;

    @JsonProperty("merged_at")
    private String mergedAt;

    public Long getId() {
        return id;
    }

    public Integer getNumber() {
        return number;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public String getState() {
        return state;
    }

    public UserInfo getUser() {
        return user;
    }

    public BranchInfo getHead() {
        return head;
    }

    public BranchInfo getBase() {
        return base;
    }

    public String getHtmlUrl() {
        return htmlUrl;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public String getMergedAt() {
        return mergedAt;
    }

    public static class UserInfo {

        private String login;

        public String getLogin() {
            return login;
        }
    }

    public static class BranchInfo {

        private String ref;

        public String getRef() {
            return ref;
        }
    }
}
