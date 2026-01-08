package com.cyberalcon.client_management.repository;

import com.cyberalcon.client_management.entity.UserRole;
import com.cyberalcon.client_management.entity.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserRoleRepository
        extends JpaRepository<UserRole, UserRoleId> {

    List<UserRole> findByUserId(Long userId);
}
