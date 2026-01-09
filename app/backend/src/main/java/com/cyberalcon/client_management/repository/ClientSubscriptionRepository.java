package com.cyberalcon.client_management.repository;

import com.cyberalcon.client_management.dto.ClientSubscriptionResponse;
import com.cyberalcon.client_management.entity.Subscription;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClientSubscriptionRepository extends Repository<Subscription, Long> {

    @Query("""
        SELECT new com.cyberalcon.client_management.dto.ClientSubscriptionResponse(
            s.id,
            s.code,
            s.name,
            s.externalAppUrl
        )
        FROM Subscription s
        JOIN ClientSubscription cs
            ON cs.subscriptionId = s.id
        WHERE cs.clientId = :clientId
        ORDER BY s.name
    """)
    List<ClientSubscriptionResponse> findSubscriptionsByClientId(
            @Param("clientId") Long clientId
    );
}
