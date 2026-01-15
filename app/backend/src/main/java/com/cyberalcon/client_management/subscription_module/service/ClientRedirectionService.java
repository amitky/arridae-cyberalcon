package com.cyberalcon.client_management.subscription_module.service;

import com.cyberalcon.client_management.subscription_module.dto.ClientRedirectRequest;
import com.cyberalcon.client_management.subscription_module.dto.ClientRedirectResponse;

public interface ClientRedirectionService {

    ClientRedirectResponse buildRedirectResponse(
            String username,
            ClientRedirectRequest request
    );
}
