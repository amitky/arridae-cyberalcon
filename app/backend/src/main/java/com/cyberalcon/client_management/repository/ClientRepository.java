package com.cyberalcon.client_management.repository;
import com.cyberalcon.client_management.dto.ClientResponse;
import com.cyberalcon.client_management.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByEmail(String email);

    Optional<Client> findByUuid(String uuid);

    boolean existsByName(String name);

    boolean existsByEmail(String email);

    @Query("""
    SELECT new com.cyberalcon.client_management.dto.ClientResponse(
        c.id,
        c.name,
        c.email,
        c.enable,
        c.createdAt
    )
    FROM Client c
    WHERE c.enable = true
    ORDER BY c.name ASC
""")
    List<ClientResponse> findAllActiveClients();
}


