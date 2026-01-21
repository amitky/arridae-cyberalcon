package com.cyberalcon.auth.security;

import com.cyberalcon.auth.login.security.JwtAuthenticationFilter;
import com.cyberalcon.auth.login.security.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldSkipFilterWhenNoAuthorizationHeader() throws Exception {

        when(request.getHeader("Authorization")).thenReturn(null);

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void shouldSkipFilterWhenHeaderIsNotBearer() throws Exception {

        when(request.getHeader("Authorization")).thenReturn("Basic abc123");

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void shouldNotAuthenticateWhenTokenInvalid() throws Exception {

        when(request.getHeader("Authorization")).thenReturn("Bearer fakeToken");
        when(jwtUtil.extractUsername("fakeToken")).thenReturn("john");
        when(jwtUtil.extractRoles("fakeToken")).thenReturn("ADMIN");
        when(jwtUtil.isTokenValid("fakeToken")).thenReturn(false);

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldAuthenticateUserWhenTokenIsValid() throws Exception {

        String token = "valid.jwt.token";

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.extractUsername(token)).thenReturn("john");
        when(jwtUtil.extractRoles(token)).thenReturn("ADMIN,USER");
        when(jwtUtil.isTokenValid(token)).thenReturn(true);
        when(jwtUtil.extractClientId(token)).thenReturn(99L);

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        UsernamePasswordAuthenticationToken auth =
                (UsernamePasswordAuthenticationToken)
                        SecurityContextHolder.getContext().getAuthentication();

        assertThat(auth).isNotNull();
        assertThat(auth.getName()).isEqualTo("john");

        assertThat(auth.getAuthorities())
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));

        Map<String, Object> details = (Map<String, Object>) auth.getDetails();
        assertThat(details.get("clientId")).isEqualTo(99L);

        verify(filterChain).doFilter(request, response);
    }
}
