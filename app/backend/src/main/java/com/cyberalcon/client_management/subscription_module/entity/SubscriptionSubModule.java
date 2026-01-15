package com.cyberalcon.client_management.subscription_module.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "subscriptions_sub_modules")
@IdClass(SubscriptionSubModuleId.class)
@Getter
@Setter
public class SubscriptionSubModule {

    @Id
    @Column(name = "subscription_id")
    private Long subscriptionId;

    @Id
    @Column(name = "sub_module_id")
    private Long subModuleId;
}
