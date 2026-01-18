package com.cyberalcon.client_management.subscription_module.service.impl;

import com.cyberalcon.client_management.subscription_module.dto.*;
import com.cyberalcon.client_management.subscription_module.repository.ClientSubSubscriptionLinkRepository;
import com.cyberalcon.client_management.subscription_module.repository.SubscriptionRepository;
import com.cyberalcon.client_management.subscription_module.repository.SubscriptionSubModuleRepository;
import com.cyberalcon.client_management.subscription_module.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final ClientSubSubscriptionLinkRepository subSubscriptionRepository;
    private final SubscriptionSubModuleRepository subscriptionSubModuleRepository;

    /**
     * Fetch subscriptions along with sub-subscriptions for client dashboard
     */
    @Override
    public List<ClientSubscriptionWithModulesResponse> getClientSubscriptionsWithModules(Long clientId) {

        log.info("START | Fetching dashboard subscriptions for clientId={}", clientId);

        // Fetch subscriptions
        List<ClientSubscriptionResponse> subscriptions =
                subscriptionRepository.findSubscriptionsByClientId(clientId);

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
                subscriptionRepository.findSubscriptionsByClientId(clientId);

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

//    @Override
//    public List<SubscriptionWithSubModulesDropdownResponse> getSubscriptionsForDropdown() {
//
//        log.info("Fetching subscriptions for client creation dropdown");
//
//        List<SubscriptionWithSubModulesDropdownResponse> subscriptions =
//                subscriptionRepository.findAllForDropdown();
//
//        log.info("Fetched {} subscriptions for dropdown", subscriptions.size());
//
//        return subscriptions;
//    }

    @Override
    public List<SubscriptionWithSubModulesDropdownResponse>
    getSubscriptionsWithSubModulesForDropdown() {

        log.info("START | Fetching subscriptions with sub-modules for admin dropdown");


        List<SubscriptionDropdownResponse> subscriptions
                = subscriptionRepository.findAllForDropdown();

        List<SubscriptionWithSubModulesDropdownResponse> response =
                subscriptions.stream()
                        .map(subscription -> {

                            log.debug(
                                    "Fetching sub-modules for subscriptionId={} code={}",
                                    subscription.getId(),
                                    subscription.getCode()
                            );

                            List<SubSubscriptionDropdownResponse> subModules =
                                    subscriptionSubModuleRepository
                                            .findSubModulesForDropdown(subscription.getId());

                            return new SubscriptionWithSubModulesDropdownResponse(
                                    subscription.getId(),
                                    subscription.getCode(),
                                    subscription.getName(),
                                    subModules
                            );
                        })
                        .toList();

        log.info(
                "END | Dropdown subscriptions prepared | totalSubscriptions={}",
                response.size()
        );

        return response;
    }

}
