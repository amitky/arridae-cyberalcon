package com.cyberalcon.client_management.subscription_module.controller;


import com.cyberalcon.client_management.subscription_module.dto.SubscriptionDropdownResponse;
import com.cyberalcon.client_management.subscription_module.service.ClientSubscriptionService;
import com.cyberalcon.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminSubscriptionController {

    private final ClientSubscriptionService subscriptionService;

    @GetMapping("/subscriptions")
    public ResponseEntity<ApiResponse<List<SubscriptionDropdownResponse>>> getSubscriptions() {

        log.info("GET /api/admin/subscriptions called");

        List<SubscriptionDropdownResponse> response =
                subscriptionService.getSubscriptionsForDropdown();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Subscriptions fetched successfully",
                        response
                )
        );
    }
}
