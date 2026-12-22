
package com.printelligence.pr_intelligence_backend.ai;

import com.printelligence.pr_intelligence_backend.dto.AIReviewResponse;
import com.printelligence.pr_intelligence_backend.entity.ReviewFinding;
import com.printelligence.pr_intelligence_backend.review.ReviewFindingService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AIReviewOrchestrationService {

    private final AIReviewService aiReviewService;
    private final ReviewFindingService reviewFindingService;

    public AIReviewOrchestrationService(
            AIReviewService aiReviewService,
            ReviewFindingService reviewFindingService) {

        this.aiReviewService = aiReviewService;
        this.reviewFindingService = reviewFindingService;
    }

    public List<ReviewFinding> reviewAndSave(
            Long reviewJobId,
            String filename,
            String patch) {

        // Step 1: Send code diff to Groq AI
        String rawResponse = aiReviewService.reviewCode(
                filename,
                patch
        );

        // Step 2: Convert JSON into Java object
        AIReviewResponse aiResponse =
                aiReviewService.parseReviewResponse(rawResponse);

        // Step 3: Save AI findings in MySQL
        return reviewFindingService.saveFindings(
                reviewJobId,
                aiResponse
        );
    }
}
