package com.cyberalcon.user_management.controller;

import com.cyberalcon.auth.login.entity.UserAccount;
import com.cyberalcon.auth.login.repository.UserAccountRepository;
import com.cyberalcon.auth.login.security.JwtUtil;
import com.cyberalcon.user_management.config.TestSecurityConfig;
import com.cyberalcon.user_management.dto.*;
import com.cyberalcon.user_management.service.UserManagementService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserManagementController.class)
@Import(TestSecurityConfig.class)
class UserManagementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserManagementService userManagementService;

    @MockBean
    private UserAccountRepository userAccountRepository;

    @MockBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    //  GET USERS
    @Test
    @WithMockUser(roles = "ADMIN")
    void getUsers_success() throws Exception {

        UserListResponse user = new UserListResponse(
                1L,
                "kanha02",
                "kanha@cyberalcon.com",
                "Kanha",
                "Routa",
                UserType.INTERNAL,
                null,
                true,
                LocalDateTime.now()
        );

        PagedResponse<UserListResponse> pagedResponse =
                new PagedResponse<>(List.of(user), 0, 5, 1, 1, true);

        Mockito.when(userManagementService.getAllUsers(
                0, 5, null, null, null, null
        )).thenReturn(pagedResponse);

        mockMvc.perform(get("/api/users")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].username").value("kanha02"));
    }

    // CREATE USER
    @Test
    @WithMockUser(username = "admin1", roles = "ADMIN")
    void createUser_success() throws Exception {

        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("testuser");
        request.setEmail("test@cyberalcon.com");
        request.setFirstName("Test");
        request.setLastName("User");
        request.setRoles("USER");
        request.setUserType(UserType.INTERNAL);
        request.setActive(true);
        request.setPassword("Test@123");

        UserAccount admin = new UserAccount();
        admin.setId(10L);
        admin.setUsername("admin1");

        Mockito.when(userAccountRepository.findByUsername("admin1"))
                .thenReturn(Optional.of(admin));

        CreateUserResponse response = new CreateUserResponse(
                2L,
                "testuser",
                "test@cyberalcon.com",
                UserType.INTERNAL,
                null,
                true,
                LocalDateTime.now(),
                10L
        );

        Mockito.when(userManagementService.createUser(
                Mockito.any(CreateUserRequest.class),
                Mockito.eq(10L))
        ).thenReturn(response);

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.username").value("testuser"))
                .andExpect(jsonPath("$.data.email").value("test@cyberalcon.com"))
                .andExpect(jsonPath("$.data.createdBy").value(10L));
    }

    //  UPDATE USER
    @Test
    @WithMockUser(username = "admin1", roles = "ADMIN")
    void updateUser_success() throws Exception {

        UpdateUserRequest request = new UpdateUserRequest();
        request.setFirstName("Kanha");
        request.setLastName("Routa");
        request.setEmail("updated@cyberalcon.com");
        request.setRoles("ADMIN");
        request.setUserType(UserType.INTERNAL);
        request.setActive(true);

        UserAccount admin = new UserAccount();
        admin.setId(10L);
        admin.setUsername("admin1");

        Mockito.when(userAccountRepository.findByUsername("admin1"))
                .thenReturn(Optional.of(admin));

        UserListResponse response = new UserListResponse(
                1L,
                "kanha02",
                "updated@cyberalcon.com",
                "Kanha",
                "Routa",
                UserType.INTERNAL,
                null,
                true,
                LocalDateTime.now()
        );

        Mockito.when(userManagementService.updateUser(
                Mockito.eq(1L), Mockito.any(), Mockito.eq(10L)
        )).thenReturn(response);

        mockMvc.perform(put("/api/users/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email")
                        .value("updated@cyberalcon.com"));
    }

    // DELETE USER
    @Test
    @WithMockUser(username = "admin1", roles = "ADMIN")
    void deleteUser_success() throws Exception {

        Mockito.doNothing()
                .when(userManagementService)
                .softDeleteUser(5L, "admin1");

        mockMvc.perform(delete("/api/users/5")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("User deactivated successfully"));
    }

    //  REACTIVATE USER
    @Test
    @WithMockUser(roles = "ADMIN")
    void reactivateUser_success() throws Exception {

        Mockito.doNothing()
                .when(userManagementService)
                .reactivateUser(5L, "admin1");

        mockMvc.perform(put("/api/users/5/reactivate")
                        .header("X-Username", "admin1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("User reactivated successfully"));
    }
}
