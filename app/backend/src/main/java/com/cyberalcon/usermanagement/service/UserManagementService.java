package com.cyberalcon.usermanagement.service;

import com.cyberalcon.usermanagement.dto.*;
//import com.cyberalcon.usermanagement.dto.UpdateUserRequest;


public interface UserManagementService {

    PagedResponse<UserListResponse> getAllUsersForManagement(int page, int size, String search);

    CreateUserResponse createUser(CreateUserRequest request, Long loggedInAdminId);

    UserListResponse updateUser(Long userId, UpdateUserRequest request, Long adminId);

    void softDeleteUser(Long userId, String adminUsername);


}
