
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
}
