package com.cyberalcon.usermanagement.service;

import com.cyberalcon.usermanagement.dto.*;
import com.cyberalcon.usermanagement.dto.CreateUserRequest;
import com.cyberalcon.usermanagement.dto.PagedResponse;
import com.cyberalcon.usermanagement.dto.UpdateUserRequest;
import com.cyberalcon.usermanagement.dto.UserListResponse;


public interface UserManagementService {

    PagedResponse<UserListResponse> getAllUsersForManagement(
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
