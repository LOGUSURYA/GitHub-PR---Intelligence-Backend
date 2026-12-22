
package com.printelligence.pr_intelligence_backend.review;

import com.printelligence.pr_intelligence_backend.dto.AIReviewResponse;
import com.printelligence.pr_intelligence_backend.entity.ReviewFinding;
import com.printelligence.pr_intelligence_backend.entity.ReviewJob;
import com.printelligence.pr_intelligence_backend.repository.ReviewFindingRepository;
import com.printelligence.pr_intelligence_backend.repository.ReviewJobRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ReviewFindingService {

    private final ReviewFindingRepository reviewFindingRepository;
    private final ReviewJobRepository reviewJobRepository;

    public ReviewFindingService(
            ReviewFindingRepository reviewFindingRepository,
            ReviewJobRepository reviewJobRepository) {

        this.reviewFindingRepository = reviewFindingRepository;
        this.reviewJobRepository = reviewJobRepository;
    }

    @Transactional
    public List<ReviewFinding> saveFindings(
            Long reviewJobId,
            AIReviewResponse aiResponse) {

        ReviewJob reviewJob = reviewJobRepository.findById(reviewJobId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Review job not found: " + reviewJobId));

        List<ReviewFinding> findings = new ArrayList<>();

        if (aiResponse.getFindings() == null) {
            return findings;
        }

        for (AIReviewResponse.Finding aiFinding
                : aiResponse.getFindings()) {

            ReviewFinding finding = new ReviewFinding();

            finding.setReviewJob(reviewJob);
            finding.setSeverity(aiFinding.getSeverity());
            finding.setCategory(aiFinding.getCategory());
            finding.setFilename(aiFinding.getFilename());
            finding.setLineNumber(aiFinding.getLineNumber());
            finding.setTitle(aiFinding.getTitle());
            finding.setDescription(aiFinding.getDescription());
            finding.setSuggestedFix(aiFinding.getSuggestedFix());

            findings.add(finding);
        }

        return reviewFindingRepository.saveAll(findings);
    }
}
