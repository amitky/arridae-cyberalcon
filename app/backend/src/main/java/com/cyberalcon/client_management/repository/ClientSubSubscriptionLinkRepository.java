package com.cyberalcon.client_management.repository;

import com.cyberalcon.client_management.entity.ClientSubSubscriptionLink;
import com.cyberalcon.client_management.entity.ClientSubSubscriptionLinkId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClientSubSubscriptionLinkRepository
        extends JpaRepository<ClientSubSubscriptionLink, ClientSubSubscriptionLinkId> {

    List<ClientSubSubscriptionLink> findByClientId(Long clientId);
}
