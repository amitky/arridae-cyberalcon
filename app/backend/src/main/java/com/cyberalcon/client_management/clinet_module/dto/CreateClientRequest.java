package com.cyberalcon.client_management.clinet_module.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateClientRequest {

    @Valid
    @NotNull
    private ClientRequest client;

    @NotEmpty
    private List<Long> subscriptions;
}
