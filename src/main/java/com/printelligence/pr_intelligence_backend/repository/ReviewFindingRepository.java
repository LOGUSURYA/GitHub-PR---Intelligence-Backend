
package com.printelligence.pr_intelligence_backend.repository;

import com.printelligence.pr_intelligence_backend.entity.ReviewFinding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewFindingRepository
        extends JpaRepository<ReviewFinding, Long> {

    List<ReviewFinding> findByReviewJobId(Long reviewJobId);

    List<ReviewFinding> findBySeverity(String severity);

    List<ReviewFinding> findByCategory(String category);

    void deleteByReviewJobId(Long reviewJobId);
}
