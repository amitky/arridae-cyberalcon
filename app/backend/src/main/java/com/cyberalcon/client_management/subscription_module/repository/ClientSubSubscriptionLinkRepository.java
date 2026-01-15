package com.cyberalcon.client_management.subscription_module.repository;

import com.cyberalcon.client_management.subscription_module.entity.ClientSubSubscriptionLink;
import com.cyberalcon.client_management.subscription_module.entity.ClientSubSubscriptionLinkId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClientSubSubscriptionLinkRepository
        extends JpaRepository<ClientSubSubscriptionLink, ClientSubSubscriptionLinkId> {

    List<ClientSubSubscriptionLink> findByClientId(Long clientId);
}
