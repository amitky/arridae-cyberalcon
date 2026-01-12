package com.cyberalcon.client_management.service.impl;

import com.cyberalcon.client_management.entity.ClientSubscription;
import com.cyberalcon.client_management.repository.ClientRepository;
import com.cyberalcon.client_management.repository.ClientSubscriptionJpaRepository;
import com.cyberalcon.client_management.service.ClientSubscriptionAdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClientSubscriptionAdminServiceImpl
        implements ClientSubscriptionAdminService {

    private final ClientRepository clientRepository;
    private final ClientSubscriptionJpaRepository clientSubscriptionJpaRepository;

    @Override
    public void assignSubscriptions(Long clientId, List<Long> subscriptionIds) {

        //Validate client exists
        clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client not found"));

        //Assign subscriptions
        for (Long subscriptionId : subscriptionIds) {

            ClientSubscription cs = new ClientSubscription();
            cs.setClientId(clientId);
            cs.setSubscriptionId(subscriptionId);

            clientSubscriptionJpaRepository.save(cs);
        }
    }
}
