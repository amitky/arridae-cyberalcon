package com.cyberalcon.client_management.clinet_module.service.impl;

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

    @Override
    public List<ClientResponse> getAllClients() {

        log.info("Fetching all active clients (dropdown)");

        return clientRepository.findAllActiveClients();
    }

    @Override
    public PagedResponse<ClientResponse> getAllClients(
            String name,
            int page,
            int size
    ) {
        log.info("Searching clients | name={}, page={}, size={}",
                name, page, size);

        PageRequest pageable = PageRequest.of(page, size);
        Page<ClientResponse> result =
                clientRepository.searchClients(name, pageable);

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

        log.info("Deactivating client with id={}", clientId);

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new BusinessException("Client not found"));

        if (!client.isEnable()) {
            log.warn("Client {} already inactive", clientId);
            throw new BusinessException("User is already inactive");
        }

        client.setEnable(false);
        clientRepository.save(client);

        log.info("Client {} deactivated successfully", clientId);
    }

    @Override
    public void activateClient(Long clientId) {

        log.info("Activating client with id={}", clientId);

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new BusinessException("Client not found"));

        if (client.isEnable()) {
            log.warn("Client {} already active", clientId);
            throw new BusinessException("User is already active");
        }

        client.setEnable(true);
        clientRepository.save(client);

        log.info("Client {} activated successfully", clientId);
    }

    @Override
    @Transactional
    public void updateClientEmail(Long clientId, String newEmail) {

        log.info("Updating email for clientId={}", clientId);

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> {
                    log.warn("Client not found for id={}", clientId);
                    return new BusinessException("Client not found");
                });

        // If same email → no update
        if (newEmail.equalsIgnoreCase(client.getEmail())) {
            log.info("No update needed. Email already same for clientId={}", clientId);
            throw new BusinessException("No update needed. Same Email already there..");
        }

        client.setEmail(newEmail);
        clientRepository.save(client);

        log.info("Client email updated successfully | clientId={}, email={}",
                clientId, newEmail);
    }
}
