package com.printelligence.pr_intelligence_backend.controller;
import com.printelligence.pr_intelligence_backend.entity.User;
import com.printelligence.pr_intelligence_backend.service.UserService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Create a new user
    @PostMapping
    public User createUser(@RequestBody User user) {
        return userService.createUser(user);
    }

    // Get all users
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // Get user by ID
    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    // Get user by GitHub username
    @GetMapping("/github/{username}")
    public User getUserByGithubUsername(
            @PathVariable String username) {
        return userService.getUserByGithubUsername(username);
    }
    @GetMapping("/me")
public Map<String, Object> getCurrentUser(
        @AuthenticationPrincipal OAuth2User oauthUser) {

    if (oauthUser == null) {
        throw new RuntimeException("User not authenticated");
    }

    return Map.of(
            "name", oauthUser.getAttribute("name"),
            "githubUsername", oauthUser.getAttribute("login"),
            "avatarUrl", oauthUser.getAttribute("avatar_url")
    );
}
}
