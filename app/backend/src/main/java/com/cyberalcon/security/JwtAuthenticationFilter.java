package com.cyberalcon.security;

import com.cyberalcon.entity.UserAccount;
import com.cyberalcon.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserAccountRepository userRepo;
 
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
 
        if (!StringUtils.hasText(header) || !header.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);

            return;

        }
 
        String token = header.substring(7);
 
        if (!jwtUtil.validateToken(token)) {

            filterChain.doFilter(request, response);

            return;

        }
 
        String username = jwtUtil.extractUsername(token);

        UserAccount user = userRepo.findByUsername(username).orElse(null);
 
        if (user == null) {

            filterChain.doFilter(request, response);

            return;

        }
 
        UsernamePasswordAuthenticationToken auth =

                new UsernamePasswordAuthenticationToken(user, null, null);
 
        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(auth);
 
        filterChain.doFilter(request, response);

    }

}

 