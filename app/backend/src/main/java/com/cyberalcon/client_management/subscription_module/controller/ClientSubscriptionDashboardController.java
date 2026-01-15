package com.cyberalcon.client_management.subscription_module.controller;

import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionResponse;
import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionWithModulesResponse;
import com.cyberalcon.client_management.subscription_module.service.ClientSubscriptionService;
import com.cyberalcon.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/client/subscription")
@RequiredArgsConstructor
public class ClientSubscriptionDashboardController {

    private final ClientSubscriptionService clientSubscriptionService;

    /**
     * Fetch only subscriptions assigned to the logged-in client
     */
    @GetMapping("/subscriptions")
    public ResponseEntity<ApiResponse<List<ClientSubscriptionResponse>>> getSubscriptions() {

        log.info("Client subscriptions API triggered");

        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication.getDetails() == null) {
            log.error("Authentication details not found while fetching client subscriptions");
            throw new IllegalStateException("Unauthorized access");
        }

        Map<?, ?> details = (Map<?, ?>) authentication.getDetails();
        Long clientId = (Long) details.get("clientId");

        log.debug("Fetching subscriptions for clientId={}", clientId);

        List<ClientSubscriptionResponse> clientSubscriptions =
                clientSubscriptionService.getClientSubscriptions(clientId);

        log.info("Successfully fetched {} subscriptions for clientId={}",
                clientSubscriptions.size(), clientId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Client subscriptions fetched",
                        clientSubscriptions
                )
        );
    }

    /**
     * Fetch dashboard data (subscriptions + sub-subscriptions)
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<List<ClientSubscriptionWithModulesResponse>>> getClientDashboard() {

        log.info("Client dashboard API triggered");

        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication.getDetails() == null) {
            log.error("Authentication details not found while fetching client dashboard");
            throw new IllegalStateException("Unauthorized access");
        }

        Map<?, ?> details = (Map<?, ?>) authentication.getDetails();
        Long clientId = (Long) details.get("clientId");

        log.debug("Fetching dashboard data for clientId={}", clientId);

        List<ClientSubscriptionWithModulesResponse> response =
                clientSubscriptionService.getClientSubscriptionsWithModules(clientId);

        log.info("Client dashboard loaded successfully | clientId={} | subscriptions={}",
                clientId, response.size());

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Client dashboard data", response)
        );
    }
}
