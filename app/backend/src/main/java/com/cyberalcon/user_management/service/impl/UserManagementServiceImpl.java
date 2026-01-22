package com.cyberalcon.user_management.service.impl;

import com.cyberalcon.client_management.client_module.repository.ClientRepository;
import com.cyberalcon.client_management.client_module.entity.Client;
import com.cyberalcon.auth.login.entity.UserAccount;
import com.cyberalcon.exception.BusinessException;
import com.cyberalcon.exception.ResourceNotFoundException;
import com.cyberalcon.auth.login.repository.UserAccountRepository;
import com.cyberalcon.auth.login.service.PasswordService;
import com.cyberalcon.resetpassword.service.EmailService;
import com.cyberalcon.user_management.dto.*;
import com.cyberalcon.user_management.service.UserManagementService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserManagementServiceImpl implements UserManagementService {

    private final UserAccountRepository userAccountRepository;

    private final ClientRepository clientRepository;

    private final PasswordService passwordService;

    private final EmailService emailService;

    @Override
    public PagedResponse<UserListResponse> getAllUsers(
            int page,
            int size,
            String search,
            UserType userType,
            Boolean status,
            Long clientId
    ) {

        log.debug(
                "Fetching users | page={}, size={}, search={}, userType={}, status={}, clientId={}",
                page, size, search, userType, status, clientId
        );

        PageRequest pageable = PageRequest.of(page, size);

        Page<UserListResponse> users =
                userAccountRepository.findAllUsers(
                        search,
                        userType,
                        status,
                        clientId,
                        pageable
                );

        users.forEach(dto -> {
            UserAccount user =
                    userAccountRepository.findById(dto.getId()).orElse(null);
            dto.setCanReactivate(canReactivate(user));
        });

        return new PagedResponse<>(
                users.getContent(),
                users.getNumber(),
                users.getSize(),
                users.getTotalElements(),
                users.getTotalPages(),
                users.isLast()
        );
    }


    @Transactional
    public CreateUserResponse createUser(CreateUserRequest request, Long adminId) {

        log.info("Create User request initiated by adminId={}", adminId);
        log.debug("Create User request payload: {}", request);

        // Unique checks
        if (userAccountRepository.existsByUsername(request.getUsername())) {
            log.warn("Username already exists: {}", request.getUsername());
            throw new BusinessException("Username already exists");
        }

        if (userAccountRepository.existsByEmail(request.getEmail())) {
            log.warn("Email already exists: {}", request.getEmail());
            throw new BusinessException("Email already exists");
        }

        // Validate client status if client is active then only user can be created
        if(request.getClientId() != null) {

            Optional<Client> clientOptional = clientRepository.findById(request.getClientId());
            clientOptional.ifPresent(client -> {
                if (!client.isEnable()) {
                    log.warn("Attempt to create client_user for inactive clientId={}", request.getClientId());
                    throw new BusinessException("Cannot create client user for an inactive client");
                }
            });
        }

        // Validate userType client mapping
        Client client = null;

        if (request.getUserType() == UserType.CLIENT) {
            log.info("UserType is CLIENT, validating client mapping");

            if (request.getClientId() == null) {
                log.warn("Client ID missing for CLIENT user");
                throw new BusinessException("Client must be selected for CLIENT user");
            }

            client = clientRepository.findById(request.getClientId())
                    .orElseThrow(() -> {
                        log.warn("Invalid clientId provided: {}", request.getClientId());
                        return new BusinessException("Invalid client selected");
                    });
           log.info("Client validated successfully: {}", client.getName());
        }

        if (request.getUserType() == UserType.INTERNAL && request.getClientId() != null) {
            log.warn("Internal user attempted with clientId={}", request.getClientId());
            throw new BusinessException("Internal users must not be linked to a client");
        }

        // Generate temporary password
        log.info("Hashing password received from frontend for user={}", request.getUsername());
        passwordService.validatePasswordStrength(request.getPassword());
        String hashedPassword = passwordService.hashPassword(request.getPassword());

        // Create entity
        UserAccount user = new UserAccount();
        user.setFirstLogin(Boolean.TRUE.equals(request.getForcePasswordReset()));
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setRoles(request.getRoles());
        user.setUserType(request.getUserType());
        user.setClient(client);
        user.setCreatedBy(adminId);
        user.setActive(request.isActive());
        user.setLocked(false);
        user.setPasswordHash(hashedPassword);
        user.setLastLoginAt(null);

        userAccountRepository.save(user);
        log.info("User created successfully with userId={}", user.getId());

        if (Boolean.TRUE.equals(request.getForcePasswordReset())) {

            log.info("Force password change enabled, sending credentials email to user={}", user.getUsername());

            String frontendChangePasswordUrl =
                    "https://frontend-url/change-password"; // config later

            emailService.sendNewUserCredentialsEmail(
                    user.getEmail(),
                    user.getFirstName(),
                    user.getUsername(),
                    request.getPassword(),
                    frontendChangePasswordUrl
            );
        }


        return new CreateUserResponse(
                user.getId(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getUserType(),
                client != null ? client.getName() : null,
                user.isActive(),
                user.getCreatedAt(),
                user.getCreatedBy()
        );

    }
    @Transactional
    @Override
    public UserListResponse updateUser(Long userId, UpdateUserRequest request, Long adminId) {

        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));

        // Email uniqueness check
        if (!user.getEmail().equals(request.getEmail())
                && userAccountRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already exists");
        }

        Client client = null;
        if (request.getUserType() == UserType.CLIENT) {
            if (request.getClientId() == null) {
                throw new BusinessException("Client must be selected for CLIENT user");
            }

            client = clientRepository.findById(request.getClientId())
                    .orElseThrow(() -> new BusinessException("Invalid client selected"));
        }

        if (request.getUserType() == UserType.INTERNAL) {
            client = null;
        }

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setRoles(request.getRoles());
        user.setUserType(request.getUserType());
        user.setClient(client);
        user.setActive(request.isActive());
        userAccountRepository.save(user);

        return new UserListResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getUserType(),
                client != null ? client.getName() : null,
                user.isActive(),
                user.getCreatedAt()
        );

    }

    @Transactional
    public void softDeleteUser(Long userId, String adminUsername) {

        log.info("Soft delete requested for userId={} by admin={}", userId, adminUsername);

        UserAccount admin = userAccountRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new BusinessException("Admin not found"));

        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getId().equals(admin.getId())) {
            throw new BusinessException("You cannot delete your own account");
        }

        if (!user.isActive()) {
            throw new BusinessException("User is already inactive");
        }

        user.setActive(false);
        user.setLocked(true);
        user.setDeactivationSource(DeactivationSource.MANUAL_ADMIN);
        userAccountRepository.save(user);

        log.info(
                "User soft deleted successfully. userId={}, username={}, deactivatedBy={}",
                user.getId(),
                user.getUsername(),
                adminUsername
        );
    }

    @Transactional
    public void reactivateUser(Long userId, String adminUsername) {

        log.info("Reactivate user requested for userId={} by admin={}", userId, adminUsername);

        UserAccount admin = userAccountRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new BusinessException("Admin not found"));

        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getId().equals(admin.getId())) {
            throw new BusinessException("You cannot reactivate your own account");
        }

        if (user.getUserType() == UserType.CLIENT) {

            Client client = user.getClient();

            if (client == null) {
                throw new BusinessException("Client not linked to this user");
            }

            if (!client.isEnable()) {
                throw new BusinessException(
                        "Cannot activate client user while client is inactive"
                );
            }
        }

        if (user.isActive()) {
            throw new BusinessException("User is already active");
        }

        user.setActive(true);
        user.setLocked(false);
        user.setDeactivationSource(null);

        userAccountRepository.save(user);

        log.info(
                "User reactivated successfully. userId={}, username={}, reactivatedBy={}",
                user.getId(),
                user.getUsername(),
                adminUsername
        );
    }

    private boolean canReactivate(UserAccount user) {

        if (user == null) return false;

        if (user.getUserType() == UserType.INTERNAL) return true;

        if (user.isActive()) return false;

        Client client = user.getClient();
        if (client == null || !client.isEnable()) return false;

        return true;
    }


}
