package com.cyberalcon.repository;

import com.cyberalcon.usermanagement.dto.UserListResponse;
import com.cyberalcon.entity.UserAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<UserAccount> findByIdAndActiveTrue(Long id);

    @Query("""
        SELECT new com.cyberalcon.usermanagement.dto.UserListResponse(
            u.id,
            u.username,
            u.email,
            u.firstName,
            u.userType,
            c.clientName,
            u.active,
            u.createdAt
        )
        FROM UserAccount u
        LEFT JOIN Client c ON u.id = c.id
        WHERE (:email IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%')))
        ORDER BY u.id ASC
    """)
    Page<UserListResponse> findAllUsersForManagement(
            @Param("email") String email,
            Pageable pageable
    );

}
