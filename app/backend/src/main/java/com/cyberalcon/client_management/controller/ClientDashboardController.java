package com.cyberalcon.client_management.controller;

import com.cyberalcon.common.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/client")
public class ClientDashboardController {

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard(Authentication authentication) {

        @SuppressWarnings("unchecked")
        Map<String, Object> details =
                (Map<String, Object>) authentication.getDetails();

        return ResponseEntity.ok(
                Map.of(
                        "message", "Client dashboard loaded",
                        "username", authentication.getName(),
                        "clientId", details.get("clientId")
                )
        );
    }

}
