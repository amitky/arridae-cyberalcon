package com.cyberalcon.client_management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubSubscriptionRequest {

    private String subSubscriptionCode;   // SEM, FIM, PCI_DSS, etc.
    private String subSubscriptionName;
    private boolean active;
}

