package com.cyberalcon.user_management.service;

import com.cyberalcon.client_management.clinet_module.repository.ClientRepository;
import com.cyberalcon.auth.login.entity.UserAccount;
import com.cyberalcon.exception.BusinessException;
import com.cyberalcon.auth.login.repository.UserAccountRepository;
import com.cyberalcon.auth.login.service.PasswordService;
import com.cyberalcon.user_management.dto.*;
import com.cyberalcon.user_management.service.impl.UserManagementServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserManagementServiceImplTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private PasswordService passwordService;

    @InjectMocks
    private UserManagementServiceImpl userManagementService;

    private UserAccount user;

    @BeforeEach
    void setup() {
        user = new UserAccount();
        user.setId(1L);
        user.setUsername("kanha");
        user.setEmail("kanha@cyberalcon.com");
        user.setFirstName("Kanha");
        user.setLastName("Routa");
        user.setRoles("USER");
        user.setUserType(UserType.INTERNAL);
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());
    }

    // GET USERS

    @Test
    void getAllUsers_success() {

        UserListResponse response = new UserListResponse(
                1L,
                "kanha",
                "kanha@cyberalcon.com",
                "Kanha",
                "Routa",
                UserType.INTERNAL,
                null,
                true,
                LocalDateTime.now()
        );

        Page<UserListResponse> page =
                new PageImpl<>(List.of(response), PageRequest.of(0, 5), 1);

        when(userAccountRepository.findAllUsers(
                null, null, null, null, PageRequest.of(0, 5)
        )).thenReturn(page);

        PagedResponse<UserListResponse> result =
                userManagementService.getAllUsers(
                        0, 5, null, null, null, null
                );

        assertEquals(1, result.getContent().size());
        assertEquals("kanha", result.getContent().get(0).getUsername());
    }

    //  CREATE USER
    @Test
    void createUser_success_internal() {

        // Arrange
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("newuser");
        request.setEmail("new@cyberalcon.com");
        request.setFirstName("New");
        request.setLastName("User");
        request.setRoles("USER");
        request.setUserType(UserType.INTERNAL);
        request.setActive(true);

        when(userAccountRepository.existsByUsername("newuser")).thenReturn(false);
        when(userAccountRepository.existsByEmail("new@cyberalcon.com")).thenReturn(false);

        // accept null password
        when(passwordService.hashPassword(any()))
                .thenReturn("hashedPassword");
        CreateUserResponse response =
                userManagementService.createUser(request, 10L);

        assertNotNull(response);
        assertEquals("newuser", response.getUsername());
        assertEquals("new@cyberalcon.com", response.getEmail());
        assertEquals(UserType.INTERNAL, response.getUserType());
        assertEquals(10L, response.getCreatedBy());
        assertTrue(response.isActive());

        verify(userAccountRepository).save(any(UserAccount.class));
    }


    @Test
    void createUser_usernameAlreadyExists() {

        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("existing");

        when(userAccountRepository.existsByUsername("existing")).thenReturn(true);

        assertThrows(
                BusinessException.class,
                () -> userManagementService.createUser(request, 1L)
        );
    }

    //  UPDATE USER

    @Test
    void updateUser_success() {

        UpdateUserRequest request = new UpdateUserRequest();
        request.setFirstName("Updated");
        request.setLastName("User");
        request.setEmail("updated@cyberalcon.com");
        request.setRoles("ADMIN");
        request.setUserType(UserType.INTERNAL);
        request.setActive(true);

        when(userAccountRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userAccountRepository.existsByEmail("updated@cyberalcon.com"))
                .thenReturn(false);

        UserListResponse response =
                userManagementService.updateUser(1L, request, 10L);

        assertEquals("updated@cyberalcon.com", response.getEmail());
        assertEquals("Updated", response.getFirstName());
        verify(userAccountRepository).save(user);
    }

    //  SOFT DELETE USER

    @Test
    void softDeleteUser_success() {

        UserAccount admin = new UserAccount();
        admin.setId(99L);
        admin.setUsername("admin");

        when(userAccountRepository.findByUsername("admin"))
                .thenReturn(Optional.of(admin));

        when(userAccountRepository.findById(1L))
                .thenReturn(Optional.of(user));

        userManagementService.softDeleteUser(1L, "admin");

        assertFalse(user.isActive());
        verify(userAccountRepository).save(user);
    }

    @Test
    void softDeleteUser_selfDelete_notAllowed() {

        UserAccount admin = new UserAccount();
        admin.setId(1L);
        admin.setUsername("admin");

        when(userAccountRepository.findByUsername("admin"))
                .thenReturn(Optional.of(admin));

        when(userAccountRepository.findById(1L))
                .thenReturn(Optional.of(admin));

        assertThrows(
                BusinessException.class,
                () -> userManagementService.softDeleteUser(1L, "admin")
        );
    }

    //  REACTIVATE USER

    @Test
    void reactivateUser_success() {

        UserAccount admin = new UserAccount();
        admin.setId(99L);
        admin.setUsername("admin");

        user.setActive(false);
        user.setLocked(true);

        when(userAccountRepository.findByUsername("admin"))
                .thenReturn(Optional.of(admin));

        when(userAccountRepository.findById(1L))
                .thenReturn(Optional.of(user));

        userManagementService.reactivateUser(1L, "admin");

        assertTrue(user.isActive());
        assertFalse(user.isLocked());
        verify(userAccountRepository).save(user);
    }
}
