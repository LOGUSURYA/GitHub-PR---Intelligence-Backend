package com.printelligence.pr_intelligence_backend.repository;
import com.printelligence.pr_intelligence_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByGithubUsername(String githubUsername);

    Optional<User> findByEmail(String email);

    Optional<User> findByGithubUserId(String githubUserId);
}
