package com.cyberalcon.client_management.clinet_module.service.impl;

import com.cyberalcon.auth.login.repository.UserAccountRepository;
import com.cyberalcon.client_management.clinet_module.dto.ClientResponse;
import com.cyberalcon.client_management.clinet_module.entity.Client;
import com.cyberalcon.client_management.clinet_module.repository.ClientRepository;
import com.cyberalcon.client_management.clinet_module.service.ClientService;
import com.cyberalcon.exception.BusinessException;
import com.cyberalcon.user_management.dto.PagedResponse;
import jakarta.transaction.Transactional;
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

    private final UserAccountRepository userAccountRepository;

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

        // Deactivate all active users of the client (bulk update)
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

        // Activate all inactive users of the client (bulk update)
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

        // Idempotent behavior (no-op)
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
}
