package com.cyberalcon.client_management.repository;


import com.cyberalcon.client_management.entity.ClientSubscription;
import com.cyberalcon.client_management.entity.ClientSubscriptionId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientSubscriptionJpaRepository
        extends JpaRepository<ClientSubscription, ClientSubscriptionId> {
}

