package com.cyberalcon.user_management.controller;

import com.cyberalcon.common.ApiResponse;
import com.cyberalcon.auth.login.entity.UserAccount;
import com.cyberalcon.exception.BusinessException;
import com.cyberalcon.auth.login.repository.UserAccountRepository;
import com.cyberalcon.user_management.dto.*;
import com.cyberalcon.user_management.dto.UpdateUserRequest;
import com.cyberalcon.user_management.service.UserManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserManagementController {

    private final UserManagementService userManagementService;

    private final UserAccountRepository userAccountRepository;

    // Get All Users API
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<UserListResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UserType userType,
            @RequestParam(required = false) Boolean status,
            @RequestParam(required = false) Long clientId
    ) {

        PagedResponse<UserListResponse> response =
                userManagementService.getAllUsers(
                        page,
                        size,
                        search,
                        userType,
                        status,
                        clientId
                );

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Users fetched successfully", response)
        );
    }


    @PostMapping
    public ResponseEntity<ApiResponse<CreateUserResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request,
            Authentication authentication) {

        // Extract admin username from JWT
        String adminUsername = authentication.getName();

        UserAccount admin =
                userAccountRepository.findByUsername(adminUsername)
                        .orElseThrow(() -> new BusinessException("Invalid admin"));

        CreateUserResponse response =
                userManagementService.createUser(request, admin.getId());

        return ResponseEntity.ok(
                new ApiResponse<>(true, "User created successfully", response)
        );
    }
    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserListResponse>> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRequest request,
            Authentication authentication) {

        if (authentication == null) {
            throw new BusinessException("Unauthorized: missing token");
        }

        String adminUsername = authentication.getName();

        UserAccount admin = userAccountRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new BusinessException("Invalid admin"));

        UserListResponse response =
                userManagementService.updateUser(userId, request, admin.getId());

        return ResponseEntity.ok(
                new ApiResponse<>(true, "User updated successfully", response)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable Long id,
            Authentication authentication
    ) {

        String username = authentication.getName(); // from JWT

        userManagementService.softDeleteUser(id, username);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "User deactivated successfully", null)
        );
    }

    @PutMapping("/{userId}/reactivate")
    public ResponseEntity<ApiResponse<String>> reactivateUser(
            @PathVariable Long userId,
            @RequestHeader("X-Username") String adminUsername
    ) {
        userManagementService.reactivateUser(userId, adminUsername);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "User reactivated successfully", null)
        );
    }

}
