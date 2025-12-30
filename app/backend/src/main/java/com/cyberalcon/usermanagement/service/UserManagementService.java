package com.cyberalcon.usermanagement.service;

<<<<<<< HEAD
import com.cyberalcon.usermanagement.dto.*;
//import com.cyberalcon.usermanagement.dto.UpdateUserRequest;

=======
import com.cyberalcon.usermanagement.dto.CreateUserRequest;
import com.cyberalcon.usermanagement.dto.PagedResponse;
import com.cyberalcon.usermanagement.dto.UpdateUserRequest;
import com.cyberalcon.usermanagement.dto.UserListResponse;
>>>>>>> 525e5993c930d7845f732779361cfada50f97afd

public interface UserManagementService {

    PagedResponse<UserListResponse> getAllUsersForManagement(int page, int size, String search);

    CreateUserResponse createUser(CreateUserRequest request, Long loggedInAdminId);

    UserListResponse updateUser(Long userId, UpdateUserRequest request, Long adminId);

    void softDeleteUser(Long userId, String adminUsername);


}
