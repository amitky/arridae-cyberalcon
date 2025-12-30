package com.cyberalcon.client.service;

import com.cyberalcon.client.dto.ClientResponse;
import com.cyberalcon.usermanagement.dto.PagedResponse;


public interface ClientService {

    PagedResponse<ClientResponse> getAllClients(String name, String type, int page, int size);
}
