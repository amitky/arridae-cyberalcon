package com.cyberalcon.client_management.service.impl;

import com.cyberalcon.client_management.dto.ClientSubscriptionResponse;
import com.cyberalcon.client_management.repository.ClientSubscriptionRepository;
import com.cyberalcon.client_management.service.ClientSubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
@Slf4j
@Service
@RequiredArgsConstructor
public class ClientSubscriptionServiceImpl implements ClientSubscriptionService {

    private final ClientSubscriptionRepository clientSubscriptionRepository;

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
