package com.codems.supportdesk.common.security;

import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SecurityPaths {

    @Bean("publicPaths")
    List<String> publicPaths() {
        return List.of(
                "/api/auth/register",
                "/api/auth/login",
                "/actuator/health",
                "/actuator/health/**",
                "/swagger-ui/**",
                "/v3/api-docs/**",
                "/swagger-ui.html"
        );
    }

    @Bean("adminPaths")
    List<String> adminPaths() {
        return List.of(
                "/api/admin/users/*/role"
        );
    }

    @Bean("agentPaths")
    List<String> agentPaths() {
        return List.of(
                "/api/tickets/*/assignment",
                "/api/tickets/*/assignment/automatic",
                "/api/tickets/*/status"
        );
    }
}
