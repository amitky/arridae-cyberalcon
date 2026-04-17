package com.cyberalcon.client_management.subscription_module.controller;

import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionResponse;
import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionWithModulesResponse;
import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionResponse;
import com.cyberalcon.client_management.subscription_module.service.SubscriptionService;
import com.cyberalcon.auth.login.security.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        value = SubscriptionDashboardController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class
        )
)
@AutoConfigureMockMvc(addFilters = false)
class SubscriptionDashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SubscriptionService subscriptionService;

    private void mockSecurityContext(Long clientId) {

        Map<String, Object> details = new HashMap<>();
        details.put("clientId", clientId);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "clientUser",
                        null,
                        List.of()
                );
        authentication.setDetails(details);

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldGetClientSubscriptions() throws Exception {

        mockSecurityContext(10L);

        ClientSubscriptionResponse response =
                new ClientSubscriptionResponse(
                        1L,
                        "SUB_BASIC",
                        "Basic Subscription",
                        "https://subscription.url"
                );

        when(subscriptionService.getClientSubscriptions(10L))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/client/subscription/subscriptions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Client subscriptions fetched"))
                .andExpect(jsonPath("$.data[0].code")
                        .value("SUB_BASIC"))
                .andExpect(jsonPath("$.data[0].name")
                        .value("Basic Subscription"));
    }

    @Test
    void shouldGetClientDashboard() throws Exception {

        mockSecurityContext(10L);

        SubSubscriptionResponse sub =
                new SubSubscriptionResponse(
                        1L,
                        "SUB_MOD_1",
                        "User Management",
                        "icon",
                        "description",
                        "https://module.url"
                );

        ClientSubscriptionWithModulesResponse dashboard =
                new ClientSubscriptionWithModulesResponse(
                        1L,
                        "SUB_BASIC",
                        "Basic Subscription",
                        "https://subscription.url",
                        List.of(sub)
                );

        when(subscriptionService.getClientSubscriptionsWithModules(10L))
                .thenReturn(List.of(dashboard));

        mockMvc.perform(get("/api/client/subscription/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Client dashboard data"))
                .andExpect(jsonPath("$.data[0].subscriptionCode")
                        .value("SUB_BASIC"))
                .andExpect(jsonPath("$.data[0].subSubscriptions[0].code")
                        .value("SUB_MOD_1"));
    }

    @Test
    void shouldFailWhenAuthenticationMissing() throws Exception {

        SecurityContextHolder.clearContext();

        mockMvc.perform(get("/api/client/subscription/subscriptions"))
                .andExpect(status().isInternalServerError());
    }
}
