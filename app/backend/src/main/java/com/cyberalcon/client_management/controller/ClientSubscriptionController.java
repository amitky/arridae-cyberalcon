package com.cyberalcon.client_management.controller;

import com.cyberalcon.client_management.dto.SubSubscriptionDto;
import com.cyberalcon.client_management.service.ClientSubscriptionService;
import com.cyberalcon.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/client/subscriptions")
@RequiredArgsConstructor
@Slf4j
public class ClientSubscriptionController {

    private final ClientSubscriptionService clientSubscriptionService;

    @GetMapping("/{subscriptionCode}/sub-subscriptions")
    public ResponseEntity<ApiResponse<List<SubSubscriptionDto>>> getSubSubscriptions(
            @PathVariable String subscriptionCode,
            Authentication authentication) {

        String username = authentication.getName();
        log.info("Sub-subscription fetch for user={}, subscription={}",
                username, subscriptionCode);

        List<SubSubscriptionDto> subSubscriptions =
                clientSubscriptionService.getSubSubscriptions(username, subscriptionCode);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Sub-subscriptions fetched successfully", subSubscriptions)
        );
    }
}

