package com.cyberalcon.client_management.service.impl;

import com.cyberalcon.client_management.dto.SubSubscriptionResponse;
import com.cyberalcon.client_management.dto.SubSubscriptionUrlResponse;
import com.cyberalcon.client_management.entity.SubSubscription;
import com.cyberalcon.client_management.repository.ClientSubSubscriptionRepository;
import com.cyberalcon.client_management.repository.SubSubscriptionRepository;
import com.cyberalcon.client_management.service.ClientSubSubscriptionService;
import com.cyberalcon.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientSubSubscriptionServiceImpl implements ClientSubSubscriptionService {

    private final ClientSubSubscriptionRepository repository;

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
    public SubSubscriptionUrlResponse getExternalUrl(Long subSubscriptionId) {

        log.info("Fetching external URL for subSubscriptionId={}", subSubscriptionId);

        SubSubscription subSubscription = subSubscriptionRepository
                .findById(subSubscriptionId)
                .orElseThrow(() -> {
                    log.warn("Sub-subscription not found: id={}", subSubscriptionId);
                    return new BusinessException("Sub-subscription not found");
                });

        log.debug(
                "Sub-subscription resolved | id={} | url={}",
                subSubscription.getId(),
                subSubscription.getExternalAppUrl()
        );

        return new SubSubscriptionUrlResponse(
                subSubscription.getId(),
                subSubscription.getExternalAppUrl()
        );
    }
}
 