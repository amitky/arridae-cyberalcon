package com.cyberalcon.client_management.subscription_module.service.impl;

import com.cyberalcon.client_management.subscription_module.dto.CreateClientRequest;
import com.cyberalcon.client_management.clinet_module.entity.Client;
import com.cyberalcon.client_management.clinet_module.repository.ClientRepository;
import com.cyberalcon.client_management.subscription_module.service.ClientAdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClientAdminServiceImpl implements ClientAdminService {

    private final ClientRepository clientRepository;

    @Override
    public Long createClient(CreateClientRequest request) {

        if (clientRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Client name already exists");
        }

        if (clientRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Client email already exists");
        }

        Client client = new Client();
        client.setName(request.getName());
        client.setEmail(request.getEmail());
        client.setEnable(Boolean.TRUE.equals(request.getEnable()));

        //Generate UUID
        client.setUuid(UUID.randomUUID().toString());

        clientRepository.save(client);

        return client.getId();
    }
}

