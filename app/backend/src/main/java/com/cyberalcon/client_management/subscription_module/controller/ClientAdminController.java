package com.cyberalcon.client_management.subscription_module.controller;

import com.cyberalcon.client_management.subscription_module.dto.AssignSubSubscriptionsRequest;
import com.cyberalcon.client_management.subscription_module.dto.AssignSubscriptionsRequest;
import com.cyberalcon.client_management.subscription_module.dto.CreateClientRequest;
import com.cyberalcon.client_management.subscription_module.service.ClientAdminService;
import com.cyberalcon.client_management.subscription_module.service.ClientSubSubscriptionAdminService;
import com.cyberalcon.client_management.subscription_module.service.ClientSubscriptionAdminService;
import com.cyberalcon.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/clients")
@RequiredArgsConstructor
@Slf4j
public class ClientAdminController {

    private final ClientAdminService clientAdminService;
    private final ClientSubscriptionAdminService subscriptionAdminService;
    private final ClientSubSubscriptionAdminService subSubscriptionAdminService;

    //Create Client
    @PostMapping
    public ResponseEntity<ApiResponse<Long>> createClient(
            @RequestBody CreateClientRequest request) {

        Long clientId = clientAdminService.createClient(request);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Client created successfully", clientId)
        );
    }

    //Assign Subscriptions
    @PostMapping("/{clientId}/subscriptions")
    public ResponseEntity<ApiResponse<Void>> assignSubscriptions(
            @PathVariable Long clientId,
            @RequestBody AssignSubscriptionsRequest request) {

        subscriptionAdminService.assignSubscriptions(
                clientId, request.getSubscriptionIds());

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Subscriptions assigned", null)
        );
    }

    //Assign Sub-Subscriptions
    @PostMapping("/{clientId}/sub-subscriptions")
    public ResponseEntity<ApiResponse<Void>> assignSubSubscriptions(
            @PathVariable Long clientId,
            @RequestBody AssignSubSubscriptionsRequest request) {

        subSubscriptionAdminService.assignSubSubscriptions(
                clientId,
                request.getSubscriptionId(),
                request.getSubSubscriptionIds()
        );

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Sub-subscriptions assigned", null)
        );
    }
}

