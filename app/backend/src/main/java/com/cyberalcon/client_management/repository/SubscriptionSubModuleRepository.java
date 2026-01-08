package com.cyberalcon.client_management.repository;

import com.cyberalcon.client_management.entity.SubscriptionSubModule;
import com.cyberalcon.client_management.entity.SubscriptionSubModuleId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubscriptionSubModuleRepository
        extends JpaRepository<SubscriptionSubModule, SubscriptionSubModuleId> {

    List<SubscriptionSubModule> findBySubscriptionId(Long subscriptionId);
}
