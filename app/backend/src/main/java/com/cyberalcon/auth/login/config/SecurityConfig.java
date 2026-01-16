package com.cyberalcon.auth.login.config;

import com.cyberalcon.auth.login.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // Enable CORS (uses your CorsConfig.java)
                .cors(cors -> {})

                // JWT = stateless → no CSRF needed
                .csrf(csrf -> csrf.disable())

                // No session will be created (JWT ONLY)
                .sessionManagement(sess ->
                        sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Public and protected API rules
                .formLogin(form -> form.disable())   // disable default login form
                .httpBasic(basic -> basic.disable()) // disable basic auth
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/logout",
                                "/api/auth/change-password",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/api/health"
                        ).permitAll()

                        // User Management — SUPER ADMIN ONLY
                        .requestMatchers("/api/users/**").hasRole("ADMIN")

                        // Client Management
                        .requestMatchers("/api/clients/**").hasRole("ADMIN")

                        // Subscription Management — SUPER ADMIN ONLY
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // Client Subscription Dashboard — CLIENT USER ONLY
                        .requestMatchers("/api/client/subscription/**").hasRole("CLIENT_USER")
                        .requestMatchers("/api/client/sub-subscriptions/**").hasRole("CLIENT_USER")

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
