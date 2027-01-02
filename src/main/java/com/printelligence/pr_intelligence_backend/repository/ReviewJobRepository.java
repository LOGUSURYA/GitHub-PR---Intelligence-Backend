
package com.printelligence.pr_intelligence_backend.repository;

import com.printelligence.pr_intelligence_backend.entity.ReviewJob;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReviewJobRepository extends JpaRepository<ReviewJob, Long> {

    List<ReviewJob> findByPullRequestId(Long pullRequestId);

    List<ReviewJob> findByStatus(String status);

    @Transactional
    @Modifying
    @Query("""
        UPDATE ReviewJob r
        SET r.status = 'PROCESSING',
            r.startedAt = :startedAt,
            r.completedAt = null,
            r.errorMessage = null
        WHERE r.id = :reviewJobId
          AND r.status = 'PENDING'
          AND r.currentAttemptId = :attemptId
    """)
    int claimPendingJob(
            @Param("reviewJobId") Long reviewJobId,
            @Param("attemptId") String attemptId,
            @Param("startedAt") LocalDateTime startedAt
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r
        FROM ReviewJob r
        WHERE r.status = 'PROCESSING'
          AND r.startedAt < :cutoffTime
    """)
    List<ReviewJob> findStaleProcessingJobs(
            @Param("cutoffTime") LocalDateTime cutoffTime
    );
    @Query("""
    SELECT COUNT(r)
    FROM ReviewJob r
    WHERE r.status = :status
      AND r.pullRequest.repository.user.id = :userId
""")
long countByUserIdAndStatus(
        @Param("userId") Long userId,
        @Param("status") String status
);
@Query("""
    SELECT r
    FROM ReviewJob r
    JOIN FETCH r.pullRequest pr
    JOIN FETCH pr.repository repo
    WHERE repo.user.id = :userId
    ORDER BY r.createdAt DESC
""")
List<ReviewJob> findRecentJobsByUserId(
        @Param("userId") Long userId
);
}
