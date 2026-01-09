package com.cyberalcon.client_management.service.impl;

import com.cyberalcon.client_management.dto.ClientResponse;
import com.cyberalcon.client_management.dto.ClientSubscriptionResponse;
import com.cyberalcon.client_management.repository.ClientRepository;
import com.cyberalcon.client_management.repository.ClientSubscriptionRepository;
import com.cyberalcon.client_management.service.ClientService;
import com.cyberalcon.user_management.dto.PagedResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;

    private final ClientSubscriptionRepository clientSubscriptionRepository;

    @Override
    public List<ClientResponse> getAllClients() {

        log.info("Fetching all active clients (dropdown)");

        return clientRepository.findAllActiveClients();
    }

    @Override
    public List<ClientSubscriptionResponse> getClientSubscriptions(Long clientId) {

        log.info("Fetching subscriptions for clientId={}", clientId);

        List<ClientSubscriptionResponse> subscriptions =
                clientSubscriptionRepository.findSubscriptionsByClientId(clientId);

        if (subscriptions.isEmpty()) {
            log.warn("No subscriptions assigned for clientId={}", clientId);
        }

        return subscriptions;
    }

}
