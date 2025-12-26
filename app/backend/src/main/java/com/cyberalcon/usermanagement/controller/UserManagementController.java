package com.cyberalcon.usermanagement.controller;

import com.cyberalcon.common.ApiResponse;
import com.cyberalcon.usermanagement.dto.PagedResponse;
import com.cyberalcon.usermanagement.dto.UserListResponse;
import com.cyberalcon.usermanagement.service.UserManagementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserManagementController {

    private final UserManagementService userManagementService;

    // Get All Users API
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<UserListResponse>>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {

        PagedResponse<UserListResponse> response =
                userManagementService.getAllUsersForManagement(page, size);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Users fetched successfully", response)
        );
    }
}
