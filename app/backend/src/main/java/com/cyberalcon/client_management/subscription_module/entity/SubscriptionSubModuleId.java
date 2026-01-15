package com.cyberalcon.client_management.subscription_module.entity;

import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode
public class SubscriptionSubModuleId implements Serializable {

    private Long subscriptionId;
    private Long subModuleId;
}
