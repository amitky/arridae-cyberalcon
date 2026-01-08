package com.cyberalcon.client_management.repository;

import com.cyberalcon.client_management.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByClientId(String clientId);

    boolean existsByEmail(String email);
}
