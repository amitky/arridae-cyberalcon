package com.cyberalcon.client_management.subscription_module.repository;

import com.cyberalcon.client_management.subscription_module.entity.SubSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SubSubscriptionRepository
        extends JpaRepository<SubSubscription, Long> {

    Optional<SubSubscription> findById(Long id);


    @Query("""
        SELECT ss.externalAppUrl
        FROM Subscription s
        JOIN SubscriptionSubModule sm
            ON sm.subscriptionId = s.id
        JOIN SubSubscription ss
            ON ss.id = sm.subModuleId
        WHERE s.code = :subscriptionCode
          AND ss.code = :subSubscriptionCode
          AND ss.id = :subSubscriptionId
    """)
    Optional<String> externalUrl(
            @Param("subscriptionCode") String subscriptionCode,
            @Param("subSubscriptionCode") String subSubscriptionCode,
            @Param("subSubscriptionId") Long subSubscriptionId
    );
}
