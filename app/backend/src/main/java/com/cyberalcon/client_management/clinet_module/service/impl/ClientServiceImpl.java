package com.cyberalcon.client_management.clinet_module.service.impl;

import com.cyberalcon.auth.login.repository.UserAccountRepository;
import com.cyberalcon.client_management.clinet_module.dto.ClientResponse;
import com.cyberalcon.client_management.clinet_module.dto.CreateClientRequest;
import com.cyberalcon.client_management.clinet_module.dto.CreateClientResponse;
import com.cyberalcon.client_management.clinet_module.entity.Client;
import com.cyberalcon.client_management.clinet_module.repository.ClientRepository;
import com.cyberalcon.client_management.clinet_module.service.ClientService;
import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionWithModulesResponse;
import com.cyberalcon.client_management.subscription_module.entity.ClientSubSubscriptionLink;
import com.cyberalcon.client_management.subscription_module.entity.ClientSubscription;
import com.cyberalcon.client_management.subscription_module.repository.ClientSubSubscriptionLinkRepository;
import com.cyberalcon.client_management.subscription_module.repository.ClientSubscriptionRepository;
import com.cyberalcon.client_management.subscription_module.repository.SubscriptionSubModuleRepository;
import com.cyberalcon.client_management.subscription_module.service.SubscriptionService;
import com.cyberalcon.exception.BusinessException;
import com.cyberalcon.resetpassword.service.EmailService;
import com.cyberalcon.user_management.dto.PagedResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final UserAccountRepository userAccountRepository;
    private final ClientSubscriptionRepository clientSubscriptionRepository;
    private final SubscriptionSubModuleRepository subscriptionSubModuleRepository;
    private final ClientSubSubscriptionLinkRepository clientSubSubscriptionLinkRepository;
    private final SubscriptionService subscriptionService;
    private final EmailService emailService;

    @Override
    public List<ClientResponse> getAllClients() {

        log.info("Fetching all active clients (dropdown)");

        return clientRepository.findAllActiveClients();
    }

    @Override
    public PagedResponse<ClientResponse> getAllClients(
            String search,
            Boolean status,
            int page,
            int size
    ) {
        String searchName =
                (search == null || search.trim().isEmpty())
                        ? null
                        : search.trim();

        log.info("Searching clients | searchName={}, page={}, size={}",
                searchName, page, size);

        PageRequest pageable = PageRequest.of(page, size);

        Page<ClientResponse> result =
                clientRepository.searchClients(searchName, status, pageable);

        if (page >= result.getTotalPages() && result.getTotalPages() > 0) {
            throw new IllegalArgumentException("Invalid page number");
        }

        return new PagedResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );
    }

    @Transactional
    @Override
    public void deactivateClient(Long clientId) {

        log.info("Request received to deactivate client with id={}", clientId);

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new BusinessException("Client does not exist"));

        if (!client.isEnable()) {
            log.warn("Client {} is already deactivated", clientId);
            throw new BusinessException("Client is already deactivated");
        }

        // Deactivate client
        client.setEnable(false);
        clientRepository.save(client);

        // Deactivate all active users of the client
        int affectedUsers = userAccountRepository.deactivateUsersByClientId(clientId);

        log.info("Client {} deactivated successfully. {} associated users deactivated.",
                clientId, affectedUsers);
    }

    @Transactional
    @Override
    public void activateClient(Long clientId) {

        log.info("Request received to activate client with id={}", clientId);

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new BusinessException("Client does not exist"));

        if (client.isEnable()) {
            log.warn("Client {} is already active", clientId);
            throw new BusinessException("Client is already active");
        }

        // Activate client
        client.setEnable(true);
        clientRepository.save(client);

        // Activate all inactive users of the client
        int affectedUsers = userAccountRepository.activateUsersByClientId(clientId);

        log.info("Client {} activated successfully. {} associated users activated.",
                clientId, affectedUsers);
    }

    @Override
    @Transactional
    public void updateClientEmail(Long clientId, String newEmail) {

        log.info("Request received to update email for clientId={}", clientId);

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> {
                    log.warn("Client not found for id={}", clientId);
                    return new BusinessException("Client does not exist");
                });

        String normalizedEmail = newEmail.trim().toLowerCase();

        // Idempotent behavior
        if (normalizedEmail.equalsIgnoreCase(client.getEmail())) {
            log.info("Email unchanged for clientId={}", clientId);
            throw new BusinessException(
                    "The provided email address is already associated with this client"
            );
        }

        if (clientRepository.existsByEmail(normalizedEmail)) {
            throw new BusinessException("Email is already in use");
        }

        client.setEmail(normalizedEmail);
        clientRepository.save(client);

        log.info("Client email updated successfully | clientId={}", clientId);
    }

    @Override
    @Transactional
    public CreateClientResponse createClient(CreateClientRequest request, String adminUsername) {

        log.info("Create client requested by admin={}", adminUsername);

        String clientName = request.getClient().getClientName();
        String email = request.getClient().getEmail();

        // Validations
        if (clientRepository.existsByName(clientName)) {
            throw new BusinessException("Client name already exists");
        }

        if (clientRepository.existsByEmail(email)) {
            throw new BusinessException("Client email already exists");
        }

        // Create Client
        Client client = new Client();
        client.setName(clientName);
        client.setEmail(email);
        client.setEnable(true);
        client.setUuid(UUID.randomUUID().toString());

        Client savedClient = clientRepository.save(client);
        Long clientId = savedClient.getId();

        log.info("Client created successfully. clientId={}", clientId);

        // Save subscription + sub-subscription mappings
        for (Long subscriptionId : request.getSubscriptions()) {

            ClientSubscription cs = new ClientSubscription();
            cs.setClientId(clientId);
            cs.setSubscriptionId(subscriptionId);

            clientSubscriptionRepository.save(cs);

            log.info("Mapped subscriptionId={} to clientId={}", subscriptionId, clientId);

            List<Long> subModuleIds =
                    subscriptionSubModuleRepository.findSubModuleIdsBySubscriptionId(subscriptionId);

            for (Long subModuleId : subModuleIds) {

                ClientSubSubscriptionLink link = new ClientSubSubscriptionLink();
                link.setClientId(clientId);
                link.setSubModuleId(subModuleId);
                link.setExternalAppUrl(null); // fallback to default

                clientSubSubscriptionLinkRepository.save(link);
            }

            log.info(
                    "Mapped {} sub-modules for subscriptionId={} to clientId={}",
                    subModuleIds.size(),
                    subscriptionId,
                    clientId
            );
        }

        // Fetch full subscription and sub-subscription response
        List<ClientSubscriptionWithModulesResponse> subscriptions =
                subscriptionService.getClientSubscriptionsWithModules(clientId);

        emailService.sendClientOnboardingEmail(
                savedClient.getEmail(),
                savedClient.getName(),
                subscriptions
        );

        return new CreateClientResponse(
                clientId,
                savedClient.getName(),
                savedClient.getEmail(),
                subscriptions
                        );
    }
}
