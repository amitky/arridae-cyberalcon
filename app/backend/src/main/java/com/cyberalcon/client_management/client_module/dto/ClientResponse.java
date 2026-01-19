package com.cyberalcon.client_management.client_module.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ClientResponse {

    private Long id;
    private String clientName;
    private String email;
    private boolean active;
    private LocalDateTime createdAt;
}
