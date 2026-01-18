package com.cyberalcon.client_management.clinet_module.service;

import com.cyberalcon.client_management.clinet_module.dto.ClientResponse;
import com.cyberalcon.client_management.clinet_module.dto.CreateClientRequest;
import com.cyberalcon.client_management.clinet_module.dto.CreateClientResponse;
import com.cyberalcon.user_management.dto.PagedResponse;

import java.util.List;


public interface ClientService {

    List<ClientResponse> getAllClients();

    PagedResponse<ClientResponse> getAllClients(String name, Boolean status, int page, int size);

    void deactivateClient(Long clientId);

    void activateClient(Long clientId);

    void updateClientEmail(Long clientId, String newEmail);

    CreateClientResponse createClient(CreateClientRequest request, String adminUsername);
}
