package com.cyberalcon.client_management.clinet_module.repository;
import com.cyberalcon.client_management.clinet_module.dto.ClientResponse;
import com.cyberalcon.client_management.clinet_module.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    @Query("""
    SELECT new com.cyberalcon.client_management.clinet_module.dto.ClientResponse(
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

    @Query("""
    SELECT new com.cyberalcon.client_management.clinet_module.dto.ClientResponse(
        c.id,
        c.name,
        c.email,
        c.enable,
        c.createdAt
    )
    FROM Client c
    WHERE
        (:search IS NULL
            OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
        )
        AND (:status IS NULL OR c.enable = :status)
    ORDER BY c.createdAt DESC
""")
    Page<ClientResponse> searchClients(
            @Param("search") String search,
            @Param("status") Boolean status,
            Pageable pageable
    );

    boolean existsByName(String name);

    boolean existsByEmail(String email);

    Optional<Client> findByName(String name);

}


