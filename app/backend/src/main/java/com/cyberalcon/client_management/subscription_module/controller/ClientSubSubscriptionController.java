package com.cyberalcon.client_management.subscription_module.controller;

import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionResponse;
import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionUrlRequest;
import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionUrlResponse;
import com.cyberalcon.client_management.subscription_module.service.ClientSubSubscriptionService;
import com.cyberalcon.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/client/sub-subscriptions")
@RequiredArgsConstructor
public class ClientSubSubscriptionController {

    private final ClientSubSubscriptionService service;

    @GetMapping("/{subscriptionCode}/sub-subscriptions")
    public ResponseEntity<ApiResponse<List<SubSubscriptionResponse>>> getSubSubscriptions(
            @PathVariable String subscriptionCode
    ) {

        var auth = SecurityContextHolder.getContext().getAuthentication();
        Map<?, ?> details = (Map<?, ?>) auth.getDetails();
        Long clientId = (Long) details.get("clientId");

        List<SubSubscriptionResponse> data =
                service.getSubSubscriptions(clientId, subscriptionCode);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Sub-subscriptions fetched successfully", data)
        );
    }

    @PostMapping("/external-url")
    public ResponseEntity<ApiResponse<SubSubscriptionUrlResponse>> extractUrl(
            @Valid @RequestBody SubSubscriptionUrlRequest request) {

        SubSubscriptionUrlResponse externalUrl = service.getExternalUrl(request);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "External URL fetched", externalUrl)
        );
    }
}

