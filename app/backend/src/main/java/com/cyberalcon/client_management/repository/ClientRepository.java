package com.cyberalcon.client_management.repository;
import com.cyberalcon.client_management.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByEmail(String email);

    Optional<Client> findByUuid(String uuid);

    boolean existsByName(String name);

    boolean existsByEmail(String email);
}
