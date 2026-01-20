package com.cyberalcon.auth.login.repository;

import com.cyberalcon.auth.login.entity.UserAccount;
import com.cyberalcon.user_management.dto.DeactivationSource;
import com.cyberalcon.user_management.dto.UserListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    /* Deactivate users when client is deactivated */
    @Modifying
    @Query("""
        UPDATE UserAccount u
        SET u.active = false,
            u.locked = true,
            u.deactivationSource = :source
        WHERE u.client.id = :clientId
          AND u.active = true
    """)
    int deactivateUsersByClientId(
            @Param("clientId") Long clientId,
            @Param("source") DeactivationSource source
    );

    /* Reactivate only users auto-deactivated by client */
    @Modifying
    @Query("""
        UPDATE UserAccount u
        SET u.active = true,
            u.locked = false,
            u.deactivationSource = NULL
        WHERE u.client.id = :clientId
          AND u.deactivationSource = com.cyberalcon.user_management.dto.DeactivationSource.CLIENT_INACTIVE
    """)
    int activateUsersDeactivatedByClient(@Param("clientId") Long clientId);

    /* User listing */
    @Query("""
        SELECT new com.cyberalcon.user_management.dto.UserListResponse(
            u.id,
            u.username,
            u.email,
            u.firstName,
            u.lastName,
            u.userType,
            CASE
                WHEN u.userType = com.cyberalcon.user_management.dto.UserType.CLIENT
                THEN c.name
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
            )
            AND (:userType IS NULL OR u.userType = :userType)
            AND (:status IS NULL OR u.active = :status)
            AND (
                :clientId IS NULL
                OR (u.userType = com.cyberalcon.user_management.dto.UserType.CLIENT AND c.id = :clientId)
            )
        ORDER BY u.createdAt DESC
    """)
    Page<UserListResponse> findAllUsers(
            @Param("search") String search,
            @Param("userType") com.cyberalcon.user_management.dto.UserType userType,
            @Param("status") Boolean status,
            @Param("clientId") Long clientId,
            Pageable pageable
    );
}
