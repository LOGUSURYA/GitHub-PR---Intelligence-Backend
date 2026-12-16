
package com.printelligence.pr_intelligence_backend.config;

import com.printelligence.pr_intelligence_backend.service.UserService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    private final UserService userService;

    public SecurityConfig(UserService userService) {
        this.userService = userService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        AuthenticationSuccessHandler successHandler =
                (request, response, authentication) -> {

                    var oauthUser =
                            (org.springframework.security.oauth2.core.user.OAuth2User)
                                    authentication.getPrincipal();

                    userService.saveOrUpdateGithubUser(oauthUser);

                    response.sendRedirect("/api/test");
                };

        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()
            )
            .oauth2Login(oauth -> oauth
                .successHandler(successHandler)
            );

        return http.build();
    }
}
