package com.cyberalcon.client_management.service;

import com.cyberalcon.client_management.dto.ClientResponse;
import com.cyberalcon.user_management.dto.PagedResponse;

import java.util.List;


public interface ClientService {

    PagedResponse<ClientResponse> getAllClients(String name, String type, int page, int size);

    List<ClientResponse> getAllClients();

}
