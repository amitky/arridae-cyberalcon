package com.cyberalcon.client_management.subscription_module.controller;

import com.cyberalcon.auth.login.security.JwtAuthenticationFilter;
import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionResponse;
import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionUrlRequest;
import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionUrlResponse;
import com.cyberalcon.client_management.subscription_module.service.ClientSubSubscriptionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        value = SubSubscriptionController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class
        )
)
@AutoConfigureMockMvc(addFilters = false)
class SubSubscriptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClientSubSubscriptionService service;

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
    void shouldGetSubSubscriptionsBySubscriptionCode() throws Exception {

        mockSecurityContext(10L);

        SubSubscriptionResponse response =
                new SubSubscriptionResponse(
                        1L,
                        "SUB_MOD_1",
                        "User Management",
                        "icon",
                        "description",
                        "https://external.url"
                );

        when(service.getSubSubscriptions(10L, "SUB_BASIC"))
                .thenReturn(List.of(response));

        mockMvc.perform(
                        get("/api/client/sub-subscriptions/SUB_BASIC/sub-subscriptions")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Sub-subscriptions fetched successfully"))
                .andExpect(jsonPath("$.data[0].code")
                        .value("SUB_MOD_1"))
                .andExpect(jsonPath("$.data[0].name")
                        .value("User Management"));
    }

    @Test
    void shouldExtractExternalUrlSuccessfully() throws Exception {

        SubSubscriptionUrlRequest request = new SubSubscriptionUrlRequest();
        request.setSubSubscriptionId(101L);
        request.setSubscriptionCode("SUB_BASIC");
        request.setSubSubscriptionCode("SUB_MOD_1");

        SubSubscriptionUrlResponse response =
                new SubSubscriptionUrlResponse(
                        101L,
                        "SUB_BASIC",
                        "SUB_MOD_1",
                        "https://external.url"
                );

        when(service.getExternalUrl(any(SubSubscriptionUrlRequest.class)))
                .thenReturn(response);

        mockMvc.perform(
                        post("/api/client/sub-subscriptions/external-url")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("External URL fetched"))
                .andExpect(jsonPath("$.data.subSubscriptionId").value(101L))
                .andExpect(jsonPath("$.data.subscriptionCode").value("SUB_BASIC"))
                .andExpect(jsonPath("$.data.subSubscriptionCode").value("SUB_MOD_1"))
                .andExpect(jsonPath("$.data.externalUrl")
                        .value("https://external.url"));
    }

    @Test
    void shouldFailValidationWhenRequestInvalid() throws Exception {

        // missing required fields
        SubSubscriptionUrlRequest invalidRequest =
                new SubSubscriptionUrlRequest();

        mockMvc.perform(
                        post("/api/client/sub-subscriptions/external-url")
                                .contentType("application/json")
                                .content(objectMapper.writeValueAsString(invalidRequest))
                )
                .andExpect(status().isBadRequest());
    }
}
