package com.cyberalcon.client_management.controller;

import com.cyberalcon.client_management.dto.ClientSubscriptionDto;
import com.cyberalcon.client_management.service.ClientDashboardService;
import com.cyberalcon.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/client")
@RequiredArgsConstructor
@Slf4j
public class ClientDashboardController {

    private final ClientDashboardService clientDashboardService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<List<ClientSubscriptionDto>>> loadDashboard(
            Authentication authentication) {

        String username = authentication.getName();
        log.info("Client dashboard request received for user={}", username);

        List<ClientSubscriptionDto> subscriptions =
                clientDashboardService.getClientSubscriptions(username);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Client dashboard loaded successfully", subscriptions)
        );
    }
}


