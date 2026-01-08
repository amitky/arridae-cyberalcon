package com.cyberalcon.client_management.repository;

import com.cyberalcon.client_management.entity.ClientSubscription;
import com.cyberalcon.client_management.entity.ClientSubscriptionId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClientSubscriptionRepository
        extends JpaRepository<ClientSubscription, ClientSubscriptionId> {

    List<ClientSubscription> findByClientId(Long clientId);
}
