package com.cyberalcon.client_management.controller;

import com.cyberalcon.client_management.dto.ClientRedirectRequest;
import com.cyberalcon.client_management.dto.ClientRedirectResponse;
import com.cyberalcon.client_management.service.ClientRedirectionService;
import com.cyberalcon.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/client")
@RequiredArgsConstructor
@Slf4j
public class ClientRedirectionController {

    private final ClientRedirectionService clientRedirectionService;

    @PostMapping("/redirect")
    public ResponseEntity<ApiResponse<ClientRedirectResponse>> redirectClient(
            @RequestBody ClientRedirectRequest request,
            Authentication authentication) {

        String username = authentication.getName();
        log.info("Redirect request received for user={}, subscription={}, subSubscription={}",
                username, request.getSubscriptionCode(), request.getSubSubscriptionCode());

        ClientRedirectResponse response =
                clientRedirectionService.buildRedirectResponse(username, request);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Redirect authorized", response)
        );
    }
}

