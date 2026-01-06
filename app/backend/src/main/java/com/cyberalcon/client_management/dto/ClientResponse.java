package com.cyberalcon.client_management.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ClientResponse {

    private Long id;
    private String clientName;
    private String clientType;
    private boolean active;
    private LocalDateTime createdAt;
}
