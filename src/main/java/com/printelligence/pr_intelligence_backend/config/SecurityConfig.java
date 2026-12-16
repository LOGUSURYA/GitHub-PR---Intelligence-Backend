
package com.printelligence.pr_intelligence_backend.config;

import com.printelligence.pr_intelligence_backend.github.GitHubRepositorySyncService;
import com.printelligence.pr_intelligence_backend.service.UserService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    private final UserService userService;
    private final GitHubRepositorySyncService syncService;
    private final OAuth2AuthorizedClientRepository authorizedClientRepository;

    public SecurityConfig(
            UserService userService,
            GitHubRepositorySyncService syncService,
            OAuth2AuthorizedClientRepository authorizedClientRepository) {
        this.userService = userService;
        this.syncService = syncService;
        this.authorizedClientRepository = authorizedClientRepository;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        AuthenticationSuccessHandler successHandler =
                (request, response, authentication) -> {

                    var oauthUser =
                            (org.springframework.security.oauth2.core.user.OAuth2User)
                                    authentication.getPrincipal();

                    // Save or update the user
                    userService.saveOrUpdateGithubUser(oauthUser);

                    // Retrieve the GitHub access token
                    OAuth2AuthorizedClient authorizedClient =
                            authorizedClientRepository.loadAuthorizedClient(
                                    "github",
                                    authentication,
                                    request
                            );

                    // Automatically synchronize repositories
                    if (authorizedClient != null) {
                        String accessToken = authorizedClient
                                .getAccessToken()
                                .getTokenValue();

                        try {
                            var repositories = syncService.syncRepositories(
                                    accessToken,
                                    oauthUser
                            );

                            System.out.println(
                                    "Repository sync completed. Total: "
                                            + repositories.size()
                            );

                        } catch (Exception exception) {
                            System.err.println(
                                    "Repository sync failed: "
                                            + exception.getMessage()
                            );
                        }
                    }

                    response.sendRedirect("/api/test");
                };

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth ->
                        auth.anyRequest().permitAll()
                )
                .oauth2Login(oauth ->
                        oauth.successHandler(successHandler)
                );

        return http.build();
    }
}
