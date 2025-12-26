package com.cyberalcon.usermanagement.service;

import com.cyberalcon.usermanagement.dto.PagedResponse;
import com.cyberalcon.usermanagement.dto.UserListResponse;

public interface UserManagementService {

    PagedResponse<UserListResponse> getAllUsersForManagement(int page, int size);
}
