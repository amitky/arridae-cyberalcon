package com.cyberalcon.usermanagement.service.impl;

import com.cyberalcon.repository.UserAccountRepository;
import com.cyberalcon.usermanagement.dto.PagedResponse;
import com.cyberalcon.usermanagement.dto.UserListResponse;
import com.cyberalcon.usermanagement.service.UserManagementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserManagementServiceImpl implements UserManagementService {

    private final UserAccountRepository userAccountRepository;

    @Override
    public PagedResponse<UserListResponse> getAllUsersForManagement(int page, int size) {

        log.info("Fetching user list for User Management module");

        PageRequest pageable = PageRequest.of(page, size);


        Page<UserListResponse> usersPage  = userAccountRepository.findAllUsersForManagement(pageable);

        if (page >= usersPage.getTotalPages() && usersPage.getTotalPages() > 0) {
            throw new IllegalArgumentException(
                    "Page number " + page + " exceeds total pages " + usersPage.getTotalPages()
            );
        }

        log.debug("Total users fetched: {}", usersPage.getSize());

        return new PagedResponse<>(
                usersPage.getContent(),
                usersPage.getNumber(),
                usersPage.getSize(),
                usersPage.getTotalElements(),
                usersPage.getTotalPages(),
                usersPage.isLast()
        );

    }
}
