package com.football.platform.auth.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.football.platform.auth.application.JwtAuthenticationFilter;
import com.football.platform.auth.application.UserJwtAuthenticationFilter;
import com.football.platform.auth.application.AdminPermissionChecker;
import com.football.platform.auth.application.AdminPrincipal;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.common.web.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserJwtAuthenticationFilter userJwtAuthenticationFilter;
    private final ObjectMapper objectMapper;
    private final AdminPermissionChecker adminPermissionChecker;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            UserJwtAuthenticationFilter userJwtAuthenticationFilter,
            ObjectMapper objectMapper,
            AdminPermissionChecker adminPermissionChecker
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.userJwtAuthenticationFilter = userJwtAuthenticationFilter;
        this.objectMapper = objectMapper;
        this.adminPermissionChecker = adminPermissionChecker;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/admin/auth/login",
                                "/api/**",
                                "/actuator/health",
                                "/actuator/info",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()
                        .requestMatchers("/admin/**").access((authentication, context) -> {
                            if (authentication.get() == null || !authentication.get().isAuthenticated()) {
                                return new AuthorizationDecision(false);
                            }
                            Object principal = authentication.get().getPrincipal();
                            if (principal instanceof AdminPrincipal adminPrincipal) {
                                return new AuthorizationDecision(adminPermissionChecker.hasAccess(
                                        adminPrincipal.getId(),
                                        context.getRequest().getRequestURI()
                                ));
                            }
                            return new AuthorizationDecision(false);
                        })
                        .anyRequest().permitAll()
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            objectMapper.writeValue(response.getWriter(), ApiResponse.fail(CommonErrorCode.UNAUTHORIZED));
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            objectMapper.writeValue(response.getWriter(), ApiResponse.fail(CommonErrorCode.FORBIDDEN));
                        })
                )
                .addFilterBefore(userJwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
