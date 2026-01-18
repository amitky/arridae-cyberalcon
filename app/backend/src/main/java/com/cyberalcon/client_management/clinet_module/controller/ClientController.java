package com.cyberalcon.client_management.clinet_module.controller;

import com.cyberalcon.client_management.clinet_module.dto.ClientResponse;
import com.cyberalcon.client_management.clinet_module.dto.CreateClientRequest;
import com.cyberalcon.client_management.clinet_module.dto.CreateClientResponse;
import com.cyberalcon.client_management.clinet_module.dto.UpdateClientRequest;
import com.cyberalcon.client_management.clinet_module.service.ClientService;
import com.cyberalcon.common.ApiResponse;
import com.cyberalcon.user_management.dto.PagedResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    // Get all clients without pagination (for dropdowns)
    @GetMapping
    public ResponseEntity<ApiResponse<List<ClientResponse>>> getAllClients() {

        log.info("GET /api/clients - Fetching all clients (no pagination)");

        List<ClientResponse> clients = clientService.getAllClients();

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Clients fetched successfully",
                        clients)
        );
    }

    // Search clients with pagination (for client management list)
    @GetMapping("/getAllClients")
    public ResponseEntity<ApiResponse<PagedResponse<ClientResponse>>> searchClients(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        log.info("GET /api/clients/search | search={}, status={}", search, status);

        PagedResponse<ClientResponse> response =
                clientService.getAllClients(search, status, page, size);

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Clients fetched successfully",
                        response)
        );
    }

    // Deactivate client and associated users
    @PutMapping("/deactivate/{clientId}")
    public ResponseEntity<ApiResponse<Void>> deactivateClient(
            @PathVariable Long clientId) {

        clientService.deactivateClient(clientId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Client and associated users have been deactivated successfully",
                        null
                )
        );
    }

    // Activate client and associated users
    @PutMapping("/activate/{clientId}")
    public ResponseEntity<ApiResponse<Void>> activateClient(
            @PathVariable Long clientId) {

        clientService.activateClient(clientId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Client and associated users have been activated successfully",
                        null
                )
        );
    }

    // Update client email
    @PutMapping("/email/{clientId}")
    public ResponseEntity<ApiResponse<Void>> updateClientEmail(
            @PathVariable Long clientId,
            @Valid @RequestBody UpdateClientRequest request
    ) {

        log.info("PUT /api/clients/{}/email", clientId);

        clientService.updateClientEmail(clientId, request.getEmail());

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Client email updated successfully",
                        null
                )
        );
    }

    // Create new client
    @PostMapping
    public ResponseEntity<ApiResponse<CreateClientResponse>> createClient(
            @Valid @RequestBody CreateClientRequest request) {

        String adminUsername =
                SecurityContextHolder.getContext().getAuthentication().getName();

        CreateClientResponse response =
                clientService.createClient(request, adminUsername);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Client created successfully",
                        response
                )
        );
    }

}
