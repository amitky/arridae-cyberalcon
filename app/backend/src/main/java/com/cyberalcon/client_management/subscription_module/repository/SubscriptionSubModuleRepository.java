package com.cyberalcon.client_management.subscription_module.repository;

import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionDropdownResponse;
import com.cyberalcon.client_management.subscription_module.entity.SubscriptionSubModule;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubscriptionSubModuleRepository
        extends Repository<SubscriptionSubModule, Long> {

    @Query("""
        SELECT ssm.subModuleId
        FROM SubscriptionSubModule ssm
        WHERE ssm.subscriptionId = :subscriptionId
    """)
    List<Long> findSubModuleIdsBySubscriptionId(@Param("subscriptionId") Long subscriptionId);

    @Query("""
        SELECT new com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionDropdownResponse(
            ss.id,
            ss.code,
            ss.name
        )
        FROM SubSubscription ss
        JOIN SubscriptionSubModule ssm
            ON ssm.subModuleId = ss.id
        WHERE ssm.subscriptionId = :subscriptionId
        ORDER BY ss.name
    """)
    List<SubSubscriptionDropdownResponse> findSubModulesForDropdown(
            @Param("subscriptionId") Long subscriptionId
    );
}

