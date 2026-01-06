package com.cyberalcon.client_management.controller;

import com.cyberalcon.client_management.dto.ClientResponse;
import com.cyberalcon.client_management.service.ClientService;
import com.cyberalcon.common.ApiResponse;
import com.cyberalcon.user_management.dto.PagedResponse;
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

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<ClientResponse>>> searchClients(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {

        log.info("GET /api/clients/search");

        PagedResponse<ClientResponse> response =
                clientService.getAllClients(name, type, page, size);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Clients fetched successfully", response)
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ClientResponse>>> getAllClients() {

        log.info("GET /api/clients - Fetching all clients (no pagination)");

        List<ClientResponse> clients = clientService.getAllClients();

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Clients fetched successfully", clients)
        );
    }


}
