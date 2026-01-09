package com.cyberalcon.client_management.service.impl;

import com.cyberalcon.client_management.dto.SubSubscriptionResponse;
import com.cyberalcon.client_management.repository.ClientSubSubscriptionRepository;
import com.cyberalcon.client_management.service.ClientSubSubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientSubSubscriptionServiceImpl implements ClientSubSubscriptionService {

    private final ClientSubSubscriptionRepository repository;

    @Override
    public List<SubSubscriptionResponse> getSubSubscriptions(
            Long clientId,
            String subscriptionCode
    ) {

        log.info(
                "Fetching sub-subscriptions for clientId={} subscriptionCode={}",
                clientId, subscriptionCode
        );

        List<SubSubscriptionResponse> result =
                repository.findClientSubSubscriptions(clientId, subscriptionCode);

        if (result.isEmpty()) {
            log.warn(
                    "No sub-subscriptions found for clientId={} subscriptionCode={}",
                    clientId, subscriptionCode
            );
        }

        return result;
    }
}
