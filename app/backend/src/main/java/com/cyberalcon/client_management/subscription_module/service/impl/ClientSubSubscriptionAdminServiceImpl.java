package com.cyberalcon.client_management.subscription_module.service.impl;

import com.cyberalcon.client_management.subscription_module.entity.ClientSubSubscriptionLink;
import com.cyberalcon.client_management.subscription_module.entity.SubscriptionSubModule;
import com.cyberalcon.client_management.clinet_module.repository.ClientRepository;
import com.cyberalcon.client_management.subscription_module.repository.SubscriptionSubModuleRepository;
import com.cyberalcon.client_management.subscription_module.repository.ClientSubSubscriptionLinkRepository;
import com.cyberalcon.client_management.subscription_module.service.ClientSubSubscriptionAdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClientSubSubscriptionAdminServiceImpl
        implements ClientSubSubscriptionAdminService {

    private final ClientRepository clientRepository;
    private final SubscriptionSubModuleRepository subscriptionSubModuleRepository;
    private final ClientSubSubscriptionLinkRepository linkRepository;

    @Override
    public void assignSubSubscriptions(
            Long clientId,
            Long subscriptionId,
            List<Long> subSubscriptionIds) {

        clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client not found"));

        List<SubscriptionSubModule> validMappings =
                subscriptionSubModuleRepository.findBySubscriptionId(subscriptionId);

        for (Long subId : subSubscriptionIds) {

            boolean valid = validMappings.stream()
                    .anyMatch(m -> m.getSubModuleId().equals(subId));

            if (!valid) {
                throw new IllegalArgumentException(
                        "Sub-subscription does not belong to subscription");
            }

            ClientSubSubscriptionLink link = new ClientSubSubscriptionLink();
            link.setClientId(clientId);
            link.setSubModuleId(subId);

            linkRepository.save(link);
        }
    }
}
