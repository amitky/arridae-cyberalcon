package com.cyberalcon.client_management.subscription_module.controller;


import com.cyberalcon.client_management.subscription_module.dto.SubscriptionWithSubModulesDropdownResponse;
import com.cyberalcon.client_management.subscription_module.service.SubscriptionService;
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

    private final SubscriptionService subscriptionService;

//    @GetMapping("/subscriptions")
//    public ResponseEntity<ApiResponse<List<SubscriptionWithSubModulesDropdownResponse>>> getSubscriptions() {
//
//        log.info("GET /api/admin/subscriptions called");
//
//        List<SubscriptionWithSubModulesDropdownResponse> response =
//                subscriptionService.getSubscriptionsForDropdown();
//
//        return ResponseEntity.ok(
//                new ApiResponse<>(
//                        true,
//                        "Subscriptions fetched successfully",
//                        response
//                )
//        );
//    }

    @GetMapping("/subscriptions")
    public ResponseEntity<ApiResponse<List<SubscriptionWithSubModulesDropdownResponse>>>
    getSubscriptionsForDropdown() {

        log.info("GET /api/admin/subscriptions (with sub-modules)");

        List<SubscriptionWithSubModulesDropdownResponse> response =
                subscriptionService.getSubscriptionsWithSubModulesForDropdown();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Subscriptions with sub-modules fetched successfully",
                        response
                )
        );
    }

}
