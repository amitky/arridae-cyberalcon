package com.cyberalcon.resetpassword.controller;

import com.cyberalcon.auth.login.security.JwtUtil;
import com.cyberalcon.resetpassword.dto.ResetPasswordRequest;
import com.cyberalcon.resetpassword.service.PasswordResetService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doNothing;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PasswordResetController.class)
@AutoConfigureMockMvc(addFilters = false)
class PasswordResetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PasswordResetService passwordResetService;

    @MockBean
    private JwtUtil jwtUtil;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void shouldInitiatePasswordResetSuccessfully() throws Exception {

        doNothing().when(passwordResetService)
                .initiatePasswordReset(10L);

        mockMvc.perform(post("/api/password/reset-password/10")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Reset link sent successfully"));
    }

    @Test
    @WithMockUser(username = "user1")
    void shouldConfirmPasswordResetSuccessfully() throws Exception {

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("valid-reset-token");
        request.setOldPassword("OldPass@123");
        request.setNewPassword("NewPass@123");

        doNothing().when(passwordResetService)
                .resetPassword(
                        "valid-reset-token",
                        "OldPass@123",
                        "NewPass@123"
                );

        mockMvc.perform(post("/api/password/reset/confirm")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Password reset successful"));
    }


    @Test
    @WithMockUser(username = "user1")
    void shouldFailWhenRequestIsInvalid() throws Exception {

        // Missing token and passwords
        ResetPasswordRequest request = new ResetPasswordRequest();

        mockMvc.perform(post("/api/password/reset/confirm")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
