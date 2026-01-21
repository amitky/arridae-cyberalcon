package com.cyberalcon.auth.login.controller;

import com.cyberalcon.auth.audit.utils.RequestUtils;
import com.cyberalcon.auth.login.dto.LoginRequest;
import com.cyberalcon.auth.login.dto.LoginResponse;
import com.cyberalcon.auth.login.security.JwtAuthenticationFilter;
import com.cyberalcon.auth.login.security.JwtUtil;
import com.cyberalcon.auth.login.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        value = AuthController.class,
        excludeFilters = @org.springframework.context.annotation.ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class
        )
)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtUtil jwtUtil;

    @Test
    void shouldLoginSuccessfullyAndGenerateToken() throws Exception {

        LoginRequest request = new LoginRequest();
        request.setUsername("john");
        request.setPassword("password123");

        LoginResponse serviceResponse = new LoginResponse();
        serviceResponse.setUsername("john");
        serviceResponse.setRoles("ADMIN");
        serviceResponse.setUserType("INTERNAL");
        serviceResponse.setClientId(100L);
        serviceResponse.setForcePasswordChange(false);

        when(authService.validateCredentials(any(), any(), any()))
                .thenReturn(serviceResponse);

        when(jwtUtil.generateToken(
                eq("john"),
                eq("ADMIN"),
                eq("INTERNAL"),
                eq(100L)
        )).thenReturn("mock-jwt-token");

        try (MockedStatic<RequestUtils> mockedUtils = mockStatic(RequestUtils.class)) {

            mockedUtils.when(() -> RequestUtils.getClientIp(any()))
                    .thenReturn("1.1.1.1");

            mockedUtils.when(() -> RequestUtils.getClientDevice(any()))
                    .thenReturn("Chrome");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Login successful"))
                    .andExpect(jsonPath("$.data.username").value("john"))
                    .andExpect(jsonPath("$.data.token").value("mock-jwt-token"));
        }
    }

    @Test
    void shouldLoginWithoutTokenWhenForcePasswordChangeTrue() throws Exception {

        LoginRequest request = new LoginRequest();
        request.setUsername("john");
        request.setPassword("password123");

        LoginResponse serviceResponse = new LoginResponse();
        serviceResponse.setUsername("john");
        serviceResponse.setRoles("ADMIN");
        serviceResponse.setUserType("INTERNAL");
        serviceResponse.setClientId(100L);
        serviceResponse.setForcePasswordChange(true);

        when(authService.validateCredentials(any(), any(), any()))
                .thenReturn(serviceResponse);

        try (MockedStatic<RequestUtils> mockedUtils = mockStatic(RequestUtils.class)) {

            mockedUtils.when(() -> RequestUtils.getClientIp(any()))
                    .thenReturn("1.1.1.1");

            mockedUtils.when(() -> RequestUtils.getClientDevice(any()))
                    .thenReturn("Chrome");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.token").doesNotExist());
        }

        verify(jwtUtil, never()).generateToken(any(), any(), any(), any());
    }

    @Test
    void shouldChangePasswordSuccessfully() throws Exception {

        String payload = """
                {
                  "oldPassword": "abc123",
                  "newPassword": "xyz456"
                }
                """;

        doNothing().when(authService).changePassword(eq("john"), any());

        mockMvc.perform(post("/api/auth/change-password")
                        .header("X-Username", "john")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Password changed successfully"));

        verify(authService, times(1))
                .changePassword(eq("john"), any());
    }
}
