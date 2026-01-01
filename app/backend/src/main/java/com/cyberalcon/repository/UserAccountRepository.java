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
        CASE 
            WHEN u.userType = com.cyberalcon.usermanagement.dto.UserType.CLIENT
            THEN c.clientName
            ELSE NULL
        END,
        u.active,
        u.createdAt
    )
    FROM UserAccount u
    LEFT JOIN u.client c
    WHERE
        (:search IS NULL
            OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%'))
        )
        AND (:userType IS NULL OR u.userType = :userType)
        AND (:status IS NULL OR u.active = :status)
        AND (
            :clientId IS NULL
            OR (u.userType = com.cyberalcon.usermanagement.dto.UserType.CLIENT AND c.id = :clientId)
        )
    ORDER BY u.createdAt DESC
""")
    Page<UserListResponse> findAllUsersForManagement(
            @Param("search") String search,
            @Param("userType") com.cyberalcon.usermanagement.dto.UserType userType,
            @Param("status") Boolean status,
            @Param("clientId") Long clientId,
            Pageable pageable
    );



}
