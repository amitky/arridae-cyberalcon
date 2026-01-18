package com.cyberalcon.client_management.subscription_module.repository;


import com.cyberalcon.client_management.subscription_module.entity.ClientSubscription;
import com.cyberalcon.client_management.subscription_module.entity.ClientSubscriptionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClientSubscriptionRepository
        extends JpaRepository<ClientSubscription, ClientSubscriptionId> {
}

