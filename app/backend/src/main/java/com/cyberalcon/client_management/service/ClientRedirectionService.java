package com.cyberalcon.client_management.service;

import com.cyberalcon.client_management.dto.ClientRedirectRequest;
import com.cyberalcon.client_management.dto.ClientRedirectResponse;

public interface ClientRedirectionService {

    ClientRedirectResponse buildRedirectResponse(
            String username,
            ClientRedirectRequest request
    );
}
