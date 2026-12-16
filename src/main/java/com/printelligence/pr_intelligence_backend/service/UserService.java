
package com.printelligence.pr_intelligence_backend.service;

import com.printelligence.pr_intelligence_backend.entity.User;
import com.printelligence.pr_intelligence_backend.repository.UserRepository;

import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Create a user manually
    public User createUser(User user) {
        return userRepository.save(user);
    }

    // Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get user by database ID
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Get user by GitHub username
    public User getUserByGithubUsername(String username) {
        return userRepository.findByGithubUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Save or update a GitHub user
    
public User saveOrUpdateGithubUser(OAuth2User oauthUser) {

    Object githubIdAttribute = oauthUser.getAttribute("id");
    String githubUserId = githubIdAttribute.toString();

    String githubUsername = oauthUser.getAttribute("login");
    String email = oauthUser.getAttribute("email");

    User user = userRepository.findByGithubUserId(githubUserId)
            .orElseGet(User::new);

    user.setGithubUserId(githubUserId);
    user.setGithubUsername(githubUsername);

    if (email != null && !email.isBlank()) {
        user.setEmail(email);
    }

    return userRepository.save(user);
}

}
