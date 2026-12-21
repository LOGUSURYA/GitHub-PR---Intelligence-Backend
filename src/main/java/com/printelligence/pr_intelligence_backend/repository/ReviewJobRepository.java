
package com.printelligence.pr_intelligence_backend.repository;

import com.printelligence.pr_intelligence_backend.entity.ReviewJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewJobRepository extends JpaRepository<ReviewJob, Long> {

    List<ReviewJob> findByPullRequestId(Long pullRequestId);

    List<ReviewJob> findByStatus(String status);
}
