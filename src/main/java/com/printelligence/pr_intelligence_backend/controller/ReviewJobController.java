
package com.printelligence.pr_intelligence_backend.controller;

import com.printelligence.pr_intelligence_backend.dto.ReviewJobResponse;
import com.printelligence.pr_intelligence_backend.entity.ReviewJob;
import com.printelligence.pr_intelligence_backend.entity.User;
import com.printelligence.pr_intelligence_backend.repository.UserRepository;
import com.printelligence.pr_intelligence_backend.review.ReviewJobService;
import com.printelligence.pr_intelligence_backend.repository.ReviewJobRepository;
import com.printelligence.pr_intelligence_backend.repository.PullRequestRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/github/review-jobs")
public class ReviewJobController {

    private final ReviewJobService reviewJobService;
    private final ReviewJobRepository reviewJobRepository;
    private final PullRequestRepository pullRequestRepository;
    private final UserRepository userRepository;

    public ReviewJobController(
            ReviewJobService reviewJobService,
            ReviewJobRepository reviewJobRepository,
            PullRequestRepository pullRequestRepository,
            UserRepository userRepository
    ) {
        this.reviewJobService = reviewJobService;
        this.reviewJobRepository = reviewJobRepository;
        this.pullRequestRepository = pullRequestRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/{pullRequestId}")
    public ResponseEntity<?> createReviewJob(
            @PathVariable Long pullRequestId,
            @AuthenticationPrincipal OAuth2User oauthUser
    ) {

        User user = userRepository.findByGithubUserId(
                oauthUser.getAttribute("id").toString()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        );

        boolean ownsPullRequest = pullRequestRepository
                .findById(pullRequestId)
                .map(pr -> pr.getRepository().getUser().getId().equals(user.getId()))
                .orElse(false);

        if (!ownsPullRequest) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Pull request not found"));
        }

        ReviewJob reviewJob =
                reviewJobService.createReviewJob(pullRequestId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertToResponse(reviewJob));
    }

    @GetMapping("/{reviewJobId}")
    public ResponseEntity<?> getReviewJob(
            @PathVariable Long reviewJobId,
            @AuthenticationPrincipal OAuth2User oauthUser
    ) {

        User user = userRepository.findByGithubUserId(
                oauthUser.getAttribute("id").toString()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        );

        ReviewJob reviewJob = reviewJobRepository
                .findById(reviewJobId)
                .orElse(null);

        if (reviewJob == null ||
                !reviewJob.getPullRequest().getRepository()
                        .getUser().getId().equals(user.getId())) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Review job not found"));
        }

        return ResponseEntity.ok(convertToResponse(reviewJob));
    }
    @PostMapping("/{reviewJobId}/retry")
public ResponseEntity<?> retryReviewJob(
        @PathVariable Long reviewJobId,
        @AuthenticationPrincipal OAuth2User oauthUser
) {

    User user = userRepository.findByGithubUserId(
            oauthUser.getAttribute("id").toString()
    ).orElseThrow(() ->
            new RuntimeException("User not found")
    );

    ReviewJob reviewJob = reviewJobRepository
            .findById(reviewJobId)
            .orElse(null);

    if (reviewJob == null ||
            !reviewJob.getPullRequest().getRepository()
                    .getUser().getId().equals(user.getId())) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Review job not found"));
    }

    try {
        ReviewJob retriedJob =
                reviewJobService.retryReviewJob(reviewJobId);

        return ResponseEntity.ok(convertToResponse(retriedJob));

    } catch (IllegalStateException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", exception.getMessage()));
    }
}
    private ReviewJobResponse convertToResponse(ReviewJob job) {

        ReviewJobResponse response = new ReviewJobResponse();

        response.setId(job.getId());
        response.setPullRequestId(job.getPullRequest().getId());
        response.setStatus(job.getStatus());
        response.setCreatedAt(job.getCreatedAt());
        response.setStartedAt(job.getStartedAt());
        response.setCompletedAt(job.getCompletedAt());
        response.setErrorMessage(job.getErrorMessage());
        response.setRetryCount(job.getRetryCount());

        return response;
    }
}
