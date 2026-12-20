
package com.printelligence.pr_intelligence_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(
            @AuthenticationPrincipal OAuth2User user) {

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message",
                            "Not authenticated. Please login with GitHub."
                    ));
        }

        return ResponseEntity.ok(Map.of(
                "githubUsername", user.getAttribute("login"),
                "githubId", user.getAttribute("id"),
                "name", user.getAttribute("name") == null
                        ? "" : user.getAttribute("name")
        ));
    }
}
