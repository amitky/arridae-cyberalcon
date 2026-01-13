package com.cyberalcon.client_management.controller;

import com.cyberalcon.client_management.dto.SubSubscriptionResponse;
import com.cyberalcon.client_management.dto.SubSubscriptionUrlResponse;
import com.cyberalcon.client_management.service.ClientSubSubscriptionService;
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

    @GetMapping("/external-url/{id}")
    public ResponseEntity<ApiResponse<SubSubscriptionUrlResponse>> getExternalUrl(
            @PathVariable Long id) {

        log.info("GET /api/client/sub-subscriptions/{}/external-url", id);

        SubSubscriptionUrlResponse response =
                service.getExternalUrl(id);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "External URL fetched", response)
        );
    }
}

