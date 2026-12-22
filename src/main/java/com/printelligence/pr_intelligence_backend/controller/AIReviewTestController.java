
package com.printelligence.pr_intelligence_backend.controller;

import com.printelligence.pr_intelligence_backend.ai.AIReviewOrchestrationService;
import com.printelligence.pr_intelligence_backend.entity.ReviewFinding;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AIReviewTestController {

    private final AIReviewOrchestrationService orchestrationService;

    public AIReviewTestController(
            AIReviewOrchestrationService orchestrationService) {
        this.orchestrationService = orchestrationService;
    }

    @PostMapping("/review-save-test/{reviewJobId}")
    public List<ReviewFinding> testReviewAndSave(
            @PathVariable Long reviewJobId) {

        String filename = "UserService.java";

        String patch = """
                @@ -10,5 +10,8 @@
                public User findUser(Long id) {
                    String query = "SELECT * FROM users WHERE id = " + id;
                    return jdbcTemplate.queryForObject(
                        query, new UserRowMapper());
                }
                """;

        return orchestrationService.reviewAndSave(
                reviewJobId,
                filename,
                patch
        );
    }
}
