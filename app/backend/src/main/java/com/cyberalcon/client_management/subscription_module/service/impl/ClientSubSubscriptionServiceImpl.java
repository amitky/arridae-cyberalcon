package com.cyberalcon.client_management.subscription_module.service.impl;


import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionResponse;
import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionUrlRequest;
import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionUrlResponse;
import com.cyberalcon.client_management.subscription_module.repository.ClientSubSubscriptionLinkRepository;
import com.cyberalcon.client_management.subscription_module.repository.SubSubscriptionRepository;
import com.cyberalcon.client_management.subscription_module.service.ClientSubSubscriptionService;
import com.cyberalcon.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientSubSubscriptionServiceImpl implements ClientSubSubscriptionService {

    private final ClientSubSubscriptionLinkRepository repository;

    private final SubSubscriptionRepository subSubscriptionRepository;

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

    @Override
    public SubSubscriptionUrlResponse getExternalUrl(SubSubscriptionUrlRequest request) {

        log.info(
                "Resolving sub-subscription URL | subscriptionCode={}, subSubscriptionCode={}, subSubscriptionId={}",
                request.getSubscriptionCode(),
                request.getSubSubscriptionCode(),
                request.getSubSubscriptionId()
        );

        String url = subSubscriptionRepository.externalUrl(
                request.getSubscriptionCode(),
                request.getSubSubscriptionCode(),
                request.getSubSubscriptionId()
        ).orElseThrow(() -> {
            log.warn("Sub-subscription mapping not found");
            return new BusinessException("Invalid subscription or sub-subscription mapping");
        });

        return new SubSubscriptionUrlResponse(
                request.getSubSubscriptionId(),
                request.getSubscriptionCode(),
                request.getSubSubscriptionCode(),
                url
        );
    }
}
 