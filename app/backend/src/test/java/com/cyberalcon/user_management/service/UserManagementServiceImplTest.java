package com.cyberalcon.user_management.service;

import com.cyberalcon.client_management.client_module.entity.Client;
import com.cyberalcon.client_management.client_module.repository.ClientRepository;
import com.cyberalcon.auth.login.entity.UserAccount;
import com.cyberalcon.auth.login.repository.UserAccountRepository;
import com.cyberalcon.auth.login.service.PasswordService;
import com.cyberalcon.resetpassword.service.EmailService;
import com.cyberalcon.user_management.dto.*;
import com.cyberalcon.exception.BusinessException;
import com.cyberalcon.user_management.service.impl.UserManagementServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserManagementServiceImplTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private PasswordService passwordService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private UserManagementServiceImpl userManagementService;

    private UserAccount admin;
    private UserAccount user;
    private Client client;

    @BeforeEach
    void setUp() {
        admin = new UserAccount();
        admin.setId(1L);
        admin.setUsername("admin");

        user = new UserAccount();
        user.setId(5L);
        user.setUsername("testuser");
        user.setEmail("test@test.com");
        user.setActive(true);
        user.setUserType(UserType.CLIENT);

        client = new Client();
        client.setId(100L);
        client.setName("Cyber Client");
        client.setEnable(true);
    }


    @Test
    void shouldReturnPagedUsersSuccessfully() {

        UserListResponse u1 = new UserListResponse(
                1L, "user1", "u1@test.com", "A", "B",
                UserType.INTERNAL, "Cyber Client", true, LocalDateTime.now()
        );

        Page<UserListResponse> page =
                new PageImpl<>(List.of(u1), PageRequest.of(0, 10), 1);

        when(userAccountRepository.findAllUsers(
                any(), any(), any(), any(), any()))
                .thenReturn(page);

        PagedResponse<UserListResponse> response =
                userManagementService.getAllUsers(0, 10, null, null, null, null);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getContent().size());
    }


    @Test
    void shouldCreateUserSuccessfully() {

        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("newuser");
        request.setEmail("new@test.com");
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setPassword("Strong@123");
        request.setUserType(UserType.CLIENT);
        request.setClientId(100L);
        request.setActive(true);
        request.setForcePasswordReset(true);

        when(userAccountRepository.existsByUsername(any())).thenReturn(false);
        when(userAccountRepository.existsByEmail(any())).thenReturn(false);
        when(clientRepository.findById(100L)).thenReturn(Optional.of(client));
        doNothing().when(passwordService).validatePasswordStrength(any());
        when(passwordService.hashPassword(any())).thenReturn("hashedPass");

        when(userAccountRepository.save(any(UserAccount.class)))
                .thenAnswer(invocation -> {
                    UserAccount saved = invocation.getArgument(0);
                    saved.setId(10L);
                    saved.setCreatedAt(LocalDateTime.now());
                    return saved;
                });

        CreateUserResponse response =
                userManagementService.createUser(request, 1L);

        assertNotNull(response);
        assertEquals("newuser", response.getUsername());
        assertEquals("Cyber Client", response.getClientName());
        assertTrue(response.isActive());

        verify(emailService, times(1))
                .sendNewUserCredentialsEmail(any(), any(), any(), any(), any());
    }


    @Test
    void shouldThrowExceptionWhenUsernameExists() {

        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("existing");

        when(userAccountRepository.existsByUsername("existing"))
                .thenReturn(true);

        assertThrows(BusinessException.class,
                () -> userManagementService.createUser(request, 1L));
    }


    @Test
    void shouldUpdateUserSuccessfully() {

        UpdateUserRequest request = new UpdateUserRequest();
        request.setEmail("updated@test.com");
        request.setFirstName("Updated");
        request.setLastName("User");
        request.setUserType(UserType.CLIENT);
        request.setClientId(100L);
        request.setActive(true);

        when(userAccountRepository.findById(5L))
                .thenReturn(Optional.of(user));
        when(userAccountRepository.existsByEmail(any()))
                .thenReturn(false);
        when(clientRepository.findById(100L))
                .thenReturn(Optional.of(client));

        UserListResponse response =
                userManagementService.updateUser(5L, request, 1L);

        assertEquals("updated@test.com", response.getEmail());
        assertEquals("Updated", response.getFirstName());
    }


    @Test
    void shouldSoftDeleteUserSuccessfully() {

        when(userAccountRepository.findByUsername("admin"))
                .thenReturn(Optional.of(admin));
        when(userAccountRepository.findById(5L))
                .thenReturn(Optional.of(user));

        userManagementService.softDeleteUser(5L, "admin");

        verify(userAccountRepository, times(1)).save(user);
        assertFalse(user.isActive());
        assertTrue(user.isLocked());
    }

    @Test
    void shouldNotAllowAdminToDeleteHimself() {

        when(userAccountRepository.findByUsername("admin"))
                .thenReturn(Optional.of(admin));
        when(userAccountRepository.findById(1L))
                .thenReturn(Optional.of(admin));

        assertThrows(BusinessException.class,
                () -> userManagementService.softDeleteUser(1L, "admin"));
    }


    @Test
    void shouldReactivateUserSuccessfully() {

        // Arrange
        user.setActive(false);
        user.setLocked(true);
        user.setClient(client);

        when(userAccountRepository.findByUsername("admin"))
                .thenReturn(Optional.of(admin));

        when(userAccountRepository.findById(5L))
                .thenReturn(Optional.of(user));

        userManagementService.reactivateUser(5L, "admin");

        assertTrue(user.isActive());
        assertFalse(user.isLocked());
        verify(userAccountRepository, times(1)).save(user);
    }


    @Test
    void shouldNotReactivateWhenClientInactive() {

        client.setEnable(false);
        user.setClient(client);
        user.setActive(false);

        when(userAccountRepository.findByUsername("admin"))
                .thenReturn(Optional.of(admin));
        when(userAccountRepository.findById(5L))
                .thenReturn(Optional.of(user));

        assertThrows(BusinessException.class,
                () -> userManagementService.reactivateUser(5L, "admin"));
    }
}
