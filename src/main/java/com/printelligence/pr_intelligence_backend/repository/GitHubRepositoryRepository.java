
package com.printelligence.pr_intelligence_backend.repository;

import com.printelligence.pr_intelligence_backend.entity.GitHubRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GitHubRepositoryRepository
        extends JpaRepository<GitHubRepository, Long> {

    Optional<GitHubRepository> findByGithubRepositoryIdAndUserId(
            Long githubRepositoryId,
            Long userId
    );

    List<GitHubRepository> findByUserId(Long userId);

    List<GitHubRepository> findByUserIdAndSelectedTrue(Long userId);
}
