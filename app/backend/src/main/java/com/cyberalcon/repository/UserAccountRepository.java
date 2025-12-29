package com.cyberalcon.repository;

import com.cyberalcon.usermanagement.dto.UserListResponse;
import com.cyberalcon.entity.UserAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByUsername(String username);

    @Query("""
    SELECT new com.cyberalcon.usermanagement.dto.UserListResponse(
        u.id,
        u.username,
        u.email,
        u.userType,
        c.clientName,
        u.active,
        u.createdAt
    )
    FROM UserAccount u
    LEFT JOIN u.client c
    ORDER BY u.id ASC
""")
    Page<UserListResponse> findAllUsersForManagement(Pageable pageable);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<UserAccount> findByIdAndActiveTrue(Long id);

}
