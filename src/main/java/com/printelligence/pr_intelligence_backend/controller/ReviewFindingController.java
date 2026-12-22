
package com.printelligence.pr_intelligence_backend.controller;

import com.printelligence.pr_intelligence_backend.dto.ReviewFindingResponse;
import com.printelligence.pr_intelligence_backend.entity.ReviewFinding;
import com.printelligence.pr_intelligence_backend.entity.ReviewJob;
import com.printelligence.pr_intelligence_backend.entity.User;

import com.printelligence.pr_intelligence_backend.repository.ReviewFindingRepository;
import com.printelligence.pr_intelligence_backend.repository.ReviewJobRepository;
import com.printelligence.pr_intelligence_backend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/github/review-findings")
public class ReviewFindingController {

    private final ReviewFindingRepository reviewFindingRepository;
    private final ReviewJobRepository reviewJobRepository;
    private final UserRepository userRepository;

    public ReviewFindingController(
            ReviewFindingRepository reviewFindingRepository,
            ReviewJobRepository reviewJobRepository,
            UserRepository userRepository) {

        this.reviewFindingRepository = reviewFindingRepository;
        this.reviewJobRepository = reviewJobRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/{reviewJobId}")
    public ResponseEntity<?> getReviewFindings(
            @PathVariable Long reviewJobId,
            @AuthenticationPrincipal OAuth2User oauthUser) {

        User user = userRepository.findByGithubUserId(
                oauthUser.getAttribute("id").toString()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        );

        ReviewJob reviewJob = reviewJobRepository
                .findById(reviewJobId)
                .orElse(null);

        if (reviewJob == null ||
                !reviewJob.getPullRequest()
                        .getRepository()
                        .getUser()
                        .getId()
                        .equals(user.getId())) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Review job not found"));
        }

        List<ReviewFindingResponse> responses =
                reviewFindingRepository
                        .findByReviewJobId(reviewJobId)
                        .stream()
                        .map(this::convertToResponse)
                        .toList();

        return ResponseEntity.ok(responses);
    }

    private ReviewFindingResponse convertToResponse(
            ReviewFinding finding) {

        ReviewFindingResponse response =
                new ReviewFindingResponse();

        response.setId(finding.getId());
        response.setReviewJobId(
                finding.getReviewJob().getId()
        );
        response.setSeverity(finding.getSeverity());
        response.setCategory(finding.getCategory());
        response.setFilename(finding.getFilename());
        response.setLineNumber(finding.getLineNumber());
        response.setTitle(finding.getTitle());
        response.setDescription(finding.getDescription());
        response.setSuggestedFix(finding.getSuggestedFix());
        response.setCreatedAt(finding.getCreatedAt());

        return response;
    }
}
