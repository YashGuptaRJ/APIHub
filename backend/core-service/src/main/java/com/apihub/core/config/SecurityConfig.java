
package com.apihub.core.config;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.apihub.core.security.JwtAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
            List.of("http://localhost:5173")
        );

        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
        );

        configuration.setAllowedHeaders(
            List.of("Authorization", "Content-Type", "Idempotency-Key")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                .requestMatchers(
                    "/api/auth/**",
                    "/api/health",
                    "/api/keys/validate",
                    "/gateway/**"
                ).permitAll()

                .anyRequest().authenticated()
            )

            .exceptionHandling(exception -> exception

                .authenticationEntryPoint((request, response, authException) -> {

                    System.out.println("\n========== AUTHENTICATION ENTRY POINT ==========");

                    System.out.println("REQUEST URI: " + request.getRequestURI());
                    System.out.println("REQUEST METHOD: " + request.getMethod());
                    System.out.println("DISPATCHER TYPE: " + request.getDispatcherType());
                    System.out.println("FAILURE REASON: " + authException.getMessage());

                    System.out.println("AUTHENTICATION: " +
                        SecurityContextHolder.getContext().getAuthentication());

                    System.out.println("RESPONSE STATUS BEFORE: " + response.getStatus());

                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("text/plain");
                    response.getWriter().write("Unauthorized");

                    System.out.println("RESPONSE STATUS AFTER: " + response.getStatus());

                    System.out.println("================================================\n");
                })

                .accessDeniedHandler((request, response, accessDeniedException) -> {

                    System.out.println("\n========== ACCESS DENIED HANDLER ==========");

                    System.out.println("REQUEST URI: " + request.getRequestURI());
                    System.out.println("REQUEST METHOD: " + request.getMethod());
                    System.out.println("DISPATCHER TYPE: " + request.getDispatcherType());

                    System.out.println("FAILURE REASON: " +
                        accessDeniedException.getMessage());

                    System.out.println("AUTHENTICATION: " +
                        SecurityContextHolder.getContext().getAuthentication());

                    accessDeniedException.printStackTrace();

                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("text/plain");
                    response.getWriter().write("Access Denied");

                    System.out.println("RESPONSE STATUS: " + response.getStatus());

                    System.out.println("===========================================\n");
                })
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
