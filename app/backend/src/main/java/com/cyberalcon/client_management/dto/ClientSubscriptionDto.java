package com.cyberalcon.client_management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClientSubscriptionDto {

    private String subscriptionCode;     // SIM, APM, TDP, RCP
    private String subscriptionName;     // Human readable name
    private boolean active;              // true / false
}

