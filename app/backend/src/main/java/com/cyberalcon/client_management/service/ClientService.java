package com.cyberalcon.client_management.service;

import com.cyberalcon.client_management.dto.ClientResponse;
import com.cyberalcon.client_management.dto.ClientSubscriptionResponse;
import com.cyberalcon.user_management.dto.PagedResponse;

import java.util.List;


public interface ClientService {

    List<ClientResponse> getAllClients();

    PagedResponse<ClientResponse> getAllClients(String name, int page, int size);

}
