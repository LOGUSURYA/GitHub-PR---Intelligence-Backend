
package com.printelligence.pr_intelligence_backend.repository;

import com.printelligence.pr_intelligence_backend.entity.PullRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PullRequestRepository
        extends JpaRepository<PullRequest, Long> {

    Optional<PullRequest> findByGithubPrIdAndRepositoryId(
            Long githubPrId,
            Long repositoryId
    );

    List<PullRequest> findByRepositoryId(Long repositoryId);

    List<PullRequest> findByRepository_User_Id(Long userId);

    // Find PRs for a specific repository owned by a specific user
    List<PullRequest> findByRepository_IdAndRepository_User_Id(
            Long repositoryId,
            Long userId
    );
}
