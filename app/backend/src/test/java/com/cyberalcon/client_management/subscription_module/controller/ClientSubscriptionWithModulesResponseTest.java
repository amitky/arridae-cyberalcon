package com.cyberalcon.client_management.subscription_module.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SubSubscriptionResponseTest {

    @Test
    void shouldCreateSubSubscriptionResponseSuccessfully() {

        SubSubscriptionResponse response =
                new SubSubscriptionResponse(
                        1L,
                        "SUB_MOD_1",
                        "User Management",
                        "user-icon",
                        "description",
                        "https://external.url"
                );

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("SUB_MOD_1", response.getCode());
        assertEquals("User Management", response.getName());
        assertEquals("user-icon", response.getIcon());
        assertEquals("https://external.url", response.getExternalUrl());
    }
}
