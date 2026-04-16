package com.cyberalcon.client_management.subscription_module.repository;

import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionResponse;
import com.cyberalcon.client_management.subscription_module.entity.ClientSubSubscriptionLink;
import com.cyberalcon.client_management.subscription_module.entity.ClientSubSubscriptionLinkId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClientSubSubscriptionLinkRepository extends JpaRepository<ClientSubSubscriptionLink, ClientSubSubscriptionLinkId> {

    @Query("""
                SELECT new com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionResponse(
                    ss.id,
                    ss.code,
                    ss.name,
                    ss.icon,
                    ss.description,
                    COALESCE(css.externalAppUrl, ss.externalAppUrl)
                )
                FROM SubSubscription ss
                JOIN SubscriptionSubModule ssm
                    ON ssm.subModuleId = ss.id
                JOIN Subscription s
                    ON s.id = ssm.subscriptionId
                JOIN ClientSubscription cs
                    ON cs.subscriptionId = s.id
                JOIN ClientSubSubscriptionLink css
                    ON css.subModuleId = ss.id
                WHERE cs.clientId = :clientId
                  AND css.clientId = :clientId
                  AND s.code = :subscriptionCode
                ORDER BY ss.name
            """)
    List<SubSubscriptionResponse> findClientSubSubscriptions(
            @Param("clientId") Long clientId,
            @Param("subscriptionCode") String subscriptionCode
    );

    @Query("""
        SELECT new com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionResponse(
            ss.id,
            ss.code,
            ss.name,
            ss.icon,
            ss.description,
            COALESCE(css.externalAppUrl, ss.externalAppUrl)
        )
        FROM SubSubscription ss
        JOIN SubscriptionSubModule ssm
            ON ssm.subModuleId = ss.id
        LEFT JOIN ClientSubSubscriptionLink css
            ON css.subModuleId = ss.id
           AND css.clientId = :clientId
        WHERE ssm.subscriptionId = :subscriptionId
        ORDER BY ss.name
    """)
    List<SubSubscriptionResponse> findSubSubscriptions(
            @Param("clientId") Long clientId,
            @Param("subscriptionId") Long subscriptionId
    );
}
