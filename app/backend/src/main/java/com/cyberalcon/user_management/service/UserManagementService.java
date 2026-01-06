package com.cyberalcon.user_management.service;

import com.cyberalcon.user_management.dto.*;
import com.cyberalcon.user_management.dto.CreateUserRequest;
import com.cyberalcon.user_management.dto.PagedResponse;
import com.cyberalcon.user_management.dto.UpdateUserRequest;
import com.cyberalcon.user_management.dto.UserListResponse;


public interface UserManagementService {

    PagedResponse<UserListResponse> getAllUsers(
            int page,
            int size,
            String search,
            UserType userType,
            Boolean status,
            Long clientId
    );


    CreateUserResponse createUser(CreateUserRequest request, Long loggedInAdminId);

    UserListResponse updateUser(Long userId, UpdateUserRequest request, Long adminId);

    void softDeleteUser(Long userId, String adminUsername);

    void reactivateUser(Long userId, String adminUsername);


}
