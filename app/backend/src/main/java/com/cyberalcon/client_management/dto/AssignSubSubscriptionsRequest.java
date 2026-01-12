package com.cyberalcon.client_management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AssignSubSubscriptionsRequest {

    private Long subscriptionId;
    private List<Long> subSubscriptionIds;

}
