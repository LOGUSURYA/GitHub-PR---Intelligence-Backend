
package com.printelligence.pr_intelligence_backend.repository;

import com.printelligence.pr_intelligence_backend.entity.OutboxEvent;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OutboxEventRepository
        extends JpaRepository<OutboxEvent, Long> {

    List<OutboxEvent> findTop50ByStatusOrderByCreatedAtAsc(
            String status
    );

    @Transactional
    @Modifying
    @Query("""
        UPDATE OutboxEvent e
        SET e.status = 'PROCESSING',
            e.claimedAt = :claimedAt
        WHERE e.id = :eventId
          AND e.status = 'PENDING'
    """)
    int claimPendingEvent(
            @Param("eventId") Long eventId,
            @Param("claimedAt") LocalDateTime claimedAt
    );

    @Transactional
    @Modifying
    @Query("""
        UPDATE OutboxEvent e
        SET e.status = 'PENDING',
            e.claimedAt = null,
            e.errorMessage = 'Recovered stale outbox event'
        WHERE e.status = 'PROCESSING'
          AND e.claimedAt < :cutoffTime
    """)
    int recoverStaleEvents(
            @Param("cutoffTime") LocalDateTime cutoffTime
    );
}
