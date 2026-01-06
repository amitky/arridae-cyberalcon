package com.cyberalcon.controller;

import com.cyberalcon.auth.login.controller.AuthController;
import com.cyberalcon.auth.login.dto.LoginRequest;
import com.cyberalcon.auth.login.dto.LoginResponse;
import com.cyberalcon.exception.GlobalExceptionHandler;
import com.cyberalcon.auth.login.security.JwtUtil;
import com.cyberalcon.auth.login.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldLoginSuccessfully() throws Exception {

        // given
        LoginRequest request = new LoginRequest("kanha02", "Kanha@02");

        LoginResponse serviceResponse = new LoginResponse(
                "kanha02",
                "kanha@cyberalcon.com",
                "ADMIN",
                "dummy-jwt-token",
                false
        );


        when(authService.validateCredentials(any(LoginRequest.class), anyString(), anyString()))
                .thenReturn(serviceResponse);

        when(jwtUtil.generateToken(eq("kanha02"), eq("ADMIN")))
                .thenReturn("dummy-jwt-token");

        // when & then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("User-Agent", "JUnit-Test")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.data.username").value("kanha02"))
                .andExpect(jsonPath("$.data.email").value("kanha@cyberalcon.com"))
                .andExpect(jsonPath("$.data.roles").value("ADMIN"))
                .andExpect(jsonPath("$.data.token").value("dummy-jwt-token"));

    }

    @Test
    void shouldFailWhenUsernameIsMissing() throws Exception {

        LoginRequest request = new LoginRequest("", "Kanha@02");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors.username").exists());
        verifyNoInteractions(authService);
    }

    @Test
    void shouldFailWhenPasswordIsMissing() throws Exception {

        LoginRequest request = new LoginRequest("kanha02", "");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors.password").exists());
        verifyNoInteractions(authService);
    }

}
