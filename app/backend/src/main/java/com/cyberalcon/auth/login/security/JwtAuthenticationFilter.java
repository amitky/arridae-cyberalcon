package com.cyberalcon.auth.login.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // No Bearer token → skip filter
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        try {
            // Get username from token
            String username = jwtUtil.extractUsername(token);
            String role = jwtUtil.extractRoles(token);
            if (role == null) {
                log.error("JWT does not contain roles claim");
                filterChain.doFilter(request, response);
                return;
            }
            Long clientId = jwtUtil.extractClientId(token);

            // Validate token
            if (username != null && jwtUtil.isTokenValid(token)
                && SecurityContextHolder.getContext().getAuthentication() == null){

                List<SimpleGrantedAuthority> authorities =
                        List.of(role.split(","))
                                .stream()
                                .map(String::trim)
                                .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                                .toList();

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                username,
                                null,
                                authorities
                        );

                var webDetails =
                        new WebAuthenticationDetailsSource().buildDetails(request);

                Map<String, Object> details = new HashMap<>();
                details.put("web", webDetails);

                if (clientId != null) {
                    details.put("clientId", clientId);
                }

                authToken.setDetails(details);

                // Set authentication in SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authToken);

                log.info("JWT authenticated for user: {}", username);
            }

        } catch (Exception e) {
            log.error("JWT Validation Error: {}", e);
        }

        filterChain.doFilter(request, response);
    }
}

