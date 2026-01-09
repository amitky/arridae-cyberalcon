package com.cyberalcon.client_management.controller;

import com.cyberalcon.client_management.dto.ClientSubscriptionResponse;
import com.cyberalcon.client_management.dto.SubSubscriptionDto;
import com.cyberalcon.client_management.service.ClientSubscriptionService;
import com.cyberalcon.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/client")
@RequiredArgsConstructor
@Slf4j
public class ClientSubscriptionController {

    private final ClientSubscriptionService clientSubscriptionService;

    @GetMapping("/subscriptions")
    public ResponseEntity<ApiResponse<List<ClientSubscriptionResponse>>> getSubscriptions() {

        var auth = SecurityContextHolder.getContext().getAuthentication();
        Map<?, ?> details = (Map<?, ?>) auth.getDetails();
        Long clientId = (Long) details.get("clientId");

        List<ClientSubscriptionResponse> clientSubscriptions = clientSubscriptionService.getClientSubscriptions(clientId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Client subscriptions fetched",
                        clientSubscriptions
                )
        );

    }
}

