package com.cyberalcon.client_management.subscription_module.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "client_sub_subscription_links")
@IdClass(ClientSubSubscriptionLinkId.class)
@Getter
@Setter
public class ClientSubSubscriptionLink {

    @Id
    @Column(name = "client_id")
    private Long clientId;

    @Id
    @Column(name = "sub_module_id")
    private Long subModuleId;

    @Column(name = "external_app_url", length = 100)
    private String externalAppUrl;
}
