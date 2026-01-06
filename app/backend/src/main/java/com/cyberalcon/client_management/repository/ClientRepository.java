package com.cyberalcon.client_management.repository;

import com.cyberalcon.client_management.dto.ClientResponse;
import com.cyberalcon.client_management.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Long> {

    @Query("""
        SELECT new com.cyberalcon.client_management.dto.ClientResponse(
            c.id,
            c.clientName,
            c.clientType,
            c.active,
            c.createdAt
        )
        FROM Client c
        WHERE (:name IS NULL OR LOWER(c.clientName) LIKE LOWER(CONCAT('%', :name, '%')))
          AND (:type IS NULL OR c.clientType = :type)
        ORDER BY c.createdAt DESC
    """)
    Page<ClientResponse> searchClients(
            @Param("name") String name,
            @Param("type") String type,
            Pageable pageable
    );

    @Query("""
    SELECT new com.cyberalcon.client_management.dto.ClientResponse(
        c.id,
        c.clientName,
        c.clientType,
        c.active,
        c.createdAt
    )
    FROM Client c
    WHERE c.active = true
    ORDER BY c.clientName ASC
""")
    List<ClientResponse> findAllActiveClients();

}
