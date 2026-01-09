package com.cyberalcon.client_management.controller;

import com.cyberalcon.client_management.dto.ClientResponse;
import com.cyberalcon.client_management.service.ClientService;
import com.cyberalcon.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ClientResponse>>> getAllClients() {

        log.info("GET /api/clients - Fetching all clients (no pagination)");

        List<ClientResponse> clients = clientService.getAllClients();

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Clients fetched successfully", clients)
        );
    }

}
