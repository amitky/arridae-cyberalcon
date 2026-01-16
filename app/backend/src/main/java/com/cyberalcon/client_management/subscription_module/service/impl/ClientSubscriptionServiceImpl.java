package com.cyberalcon.client_management.subscription_module.service.impl;

import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionResponse;
import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionWithModulesResponse;
import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionResponse;
import com.cyberalcon.client_management.subscription_module.dto.SubscriptionDropdownResponse;
import com.cyberalcon.client_management.subscription_module.repository.ClientSubSubscriptionRepository;
import com.cyberalcon.client_management.subscription_module.repository.ClientSubscriptionRepository;
import com.cyberalcon.client_management.subscription_module.service.ClientSubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientSubscriptionServiceImpl implements ClientSubscriptionService {

    private final ClientSubscriptionRepository clientSubscriptionRepository;
    private final ClientSubSubscriptionRepository subSubscriptionRepository;

    /**
     * Fetch subscriptions along with sub-subscriptions for client dashboard
     */
    @Override
    public List<ClientSubscriptionWithModulesResponse> getClientSubscriptionsWithModules(Long clientId) {

        log.info("START | Fetching dashboard subscriptions for clientId={}", clientId);

        // Fetch subscriptions
        List<ClientSubscriptionResponse> subscriptions =
                clientSubscriptionRepository.findSubscriptionsByClientId(clientId);

        if (subscriptions.isEmpty()) {
            log.warn("No subscriptions found for clientId={}", clientId);
            return List.of();
        }

        log.debug("Found {} subscriptions for clientId={}", subscriptions.size(), clientId);

        // Build dashboard response
        List<ClientSubscriptionWithModulesResponse> response = subscriptions.stream()
                .map(subscription -> {

                    log.debug(
                            "Fetching sub-subscriptions | clientId={}, subscriptionId={}, subscriptionCode={}",
                            clientId,
                            subscription.getId(),
                            subscription.getCode()
                    );

                    List<SubSubscriptionResponse> subModules =
                            subSubscriptionRepository.findSubSubscriptions(
                                    clientId,
                                    subscription.getId()
                            );

                    log.debug(
                            "Found {} sub-subscriptions | clientId={}, subscriptionId={}",
                            subModules.size(),
                            clientId,
                            subscription.getId()
                    );

                    return new ClientSubscriptionWithModulesResponse(
                            subscription.getId(),
                            subscription.getCode(),
                            subscription.getName(),
                            subscription.getExternalUrl(),
                            subModules
                    );
                })
                .toList();

        log.info(
                "END | Dashboard subscriptions prepared | clientId={}, subscriptions={}",
                clientId,
                response.size()
        );

        return response;
    }

    /**
     * Fetch only subscriptions (no sub-modules)
     */
    @Override
    public List<ClientSubscriptionResponse> getClientSubscriptions(Long clientId) {

        log.info("START | Fetching subscriptions for clientId={}", clientId);

        List<ClientSubscriptionResponse> subscriptions =
                clientSubscriptionRepository.findSubscriptionsByClientId(clientId);

        if (subscriptions.isEmpty()) {
            log.warn("No subscriptions assigned for clientId={}", clientId);
        } else {
            log.debug(
                    "Found {} subscriptions for clientId={}",
                    subscriptions.size(),
                    clientId
            );
        }

        log.info("END | Subscription fetch completed for clientId={}", clientId);

        return subscriptions;
    }

    @Override
    public List<SubscriptionDropdownResponse> getSubscriptionsForDropdown() {

        log.info("Fetching subscriptions for client creation dropdown");

        List<SubscriptionDropdownResponse> subscriptions =
                clientSubscriptionRepository.findAllForDropdown();

        log.info("Fetched {} subscriptions for dropdown", subscriptions.size());

        return subscriptions;
    }
}
