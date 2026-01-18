package com.cyberalcon.client_management.subscription_module.repository;

import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionResponse;
import com.cyberalcon.client_management.subscription_module.dto.SubscriptionDropdownResponse;
import com.cyberalcon.client_management.subscription_module.dto.SubscriptionWithSubModulesDropdownResponse;
import com.cyberalcon.client_management.subscription_module.entity.Subscription;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubscriptionRepository extends Repository<Subscription, Long> {

    @Query("""
        SELECT new com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionResponse(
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

    @Query("""
        SELECT new com.cyberalcon.client_management.subscription_module.dto.SubscriptionDropdownResponse(
            s.id,
            s.code,
            s.name
        )
        FROM Subscription s
        WHERE s.type = 1
        ORDER BY s.name
    """)
    List<SubscriptionDropdownResponse> findAllForDropdown();
}
