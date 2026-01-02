package com.cyberalcon.resetpassword.repository;

import com.cyberalcon.resetpassword.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByToken(String token);

    void deleteByUserId(Long userId);

    void deleteByExpiresAtBefore(LocalDateTime time);

    @Modifying
    @Query("""
        UPDATE PasswordResetToken t
        SET t.used = true
        WHERE t.user.id = :userId
          AND t.used = false
    """)
    void invalidateAllActiveTokens(@Param("userId") Long userId);
}
