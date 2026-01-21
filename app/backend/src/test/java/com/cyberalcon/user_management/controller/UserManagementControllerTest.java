package com.cyberalcon.user_management.controller;

import com.cyberalcon.auth.login.entity.UserAccount;
import com.cyberalcon.auth.login.repository.UserAccountRepository;
import com.cyberalcon.auth.login.security.JwtUtil;
import com.cyberalcon.user_management.dto.*;
import com.cyberalcon.user_management.service.UserManagementService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserManagementController.class)
class UserManagementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserManagementService userManagementService;

    @MockBean
    private UserAccountRepository userAccountRepository;

    @MockBean
    private JwtUtil jwtUtil;

    private UserAccount mockAdmin() {
        UserAccount admin = new UserAccount();
        admin.setId(1L);
        admin.setUsername("admin");
        return admin;
    }


    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void shouldGetAllUsersWithPaginationSuccessfully() throws Exception {

        UserListResponse user1 = new UserListResponse(
                1L, "user1", "user1@test.com",
                "John", "Doe",
                UserType.INTERNAL, "Cyber Client",
                true, LocalDateTime.now()
        );

        PagedResponse<UserListResponse> pagedResponse =
                new PagedResponse<>(List.of(user1), 0, 10, 1, 1, true);

        when(userManagementService.getAllUsers(
                anyInt(), anyInt(), any(), any(), any(), any()))
                .thenReturn(pagedResponse);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].username").value("user1"));
    }


    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void shouldCreateUserSuccessfully() throws Exception {

        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("newuser");
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("newuser@test.com");
        request.setUserType(UserType.INTERNAL);
        request.setPassword("Password@123");
        request.setRoles(String.valueOf(List.of("ROLE_USER")));
        request.setForcePasswordReset(true);
        request.setActive(true);
        request.setClientId(100L);

        CreateUserResponse response = new CreateUserResponse(
                10L,
                "newuser",
                "John",
                "Doe",
                "newuser@test.com",
                UserType.INTERNAL,
                "Cyber Client",
                true,
                LocalDateTime.now(),
                1L
        );

        when(userAccountRepository.findByUsername("admin"))
                .thenReturn(Optional.of(mockAdmin()));

        when(userManagementService.createUser(any(CreateUserRequest.class), eq(1L)))
                .thenReturn(response);

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("newuser"));
    }


    @Test
    @WithMockUser(username = "admin")
    void shouldUpdateUserSuccessfully() throws Exception {

        UpdateUserRequest request = new UpdateUserRequest();
        request.setFirstName("Updated");
        request.setLastName("User");
        request.setEmail("updated@test.com");
        request.setActive(true);
        request.setUserType(UserType.INTERNAL);
        request.setRoles(String.valueOf(List.of("ROLE_USER")));

        UserListResponse response = new UserListResponse(
                5L, "updatedUser", "updated@test.com",
                "Updated", "User",
                UserType.INTERNAL, "Cyber Client",
                true, LocalDateTime.now()
        );

        when(userAccountRepository.findByUsername("admin"))
                .thenReturn(Optional.of(mockAdmin()));

        when(userManagementService.updateUser(eq(5L), any(), eq(1L)))
                .thenReturn(response);

        mockMvc.perform(put("/api/users/5")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("updatedUser"));
    }

    @Test
    @WithMockUser(username = "admin")
    void shouldDeleteUserSuccessfully() throws Exception {

        doNothing().when(userManagementService)
                .softDeleteUser(10L, "admin");

        mockMvc.perform(delete("/api/users/10")
                        .with(csrf()))
                .andExpect(status().isOk());
    }


    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void shouldReactivateUserSuccessfully() throws Exception {

        doNothing().when(userManagementService)
                .reactivateUser(20L, "admin");

        mockMvc.perform(put("/api/users/20/reactivate")
                        .with(csrf())
                        .header("X-Username", "admin"))
                .andExpect(status().isOk());
    }
}

