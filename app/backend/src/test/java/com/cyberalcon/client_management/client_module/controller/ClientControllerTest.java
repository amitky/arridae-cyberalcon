package com.cyberalcon.client_management.client_module.controller;

import com.cyberalcon.auth.login.security.JwtAuthenticationFilter;
import com.cyberalcon.client_management.client_module.controller.ClientController;
import com.cyberalcon.client_management.client_module.dto.*;
import com.cyberalcon.client_management.client_module.service.ClientService;
import com.cyberalcon.user_management.dto.PagedResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        value = ClientController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class
        )
)
@AutoConfigureMockMvc(addFilters = false)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClientService clientService;

    @Test
    void shouldGetAllClients() throws Exception {

        ClientResponse client =
                new ClientResponse(
                        1L,
                        "Cyber Client",
                        "client@test.com",
                        true,
                        LocalDateTime.now()
                );

        when(clientService.getAllClients())
                .thenReturn(List.of(client));

        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].clientName")
                        .value("Cyber Client"));
    }

    @Test
    void shouldSearchClientsWithPagination() throws Exception {

        ClientResponse client =
                new ClientResponse(
                        1L,
                        "Cyber Client",
                        "client@test.com",
                        true,
                        LocalDateTime.now()
                );

        PagedResponse<ClientResponse> pagedResponse =
                new PagedResponse<>(
                        List.of(client),
                        0,
                        10,
                        1,
                        1,
                        true
                );

        when(clientService.getAllClients(any(), any(), anyInt(), anyInt()))
                .thenReturn(pagedResponse);

        mockMvc.perform(get("/api/clients/getAllClients")
                        .param("search", "Cyber")
                        .param("status", "true")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].clientName")
                        .value("Cyber Client"));
    }

    @Test
    void shouldDeactivateClient() throws Exception {

        doNothing().when(clientService).deactivateClient(1L);

        mockMvc.perform(put("/api/clients/deactivate/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Client and associated users have been deactivated successfully"));
    }

    @Test
    void shouldActivateClient() throws Exception {

        doNothing().when(clientService).activateClient(1L);

        mockMvc.perform(put("/api/clients/activate/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Client and associated users have been activated successfully"));
    }

    @Test
    void shouldUpdateClientEmail() throws Exception {

        UpdateClientRequest request = new UpdateClientRequest();
        request.setEmail("new@email.com");

        doNothing().when(clientService)
                .updateClientEmail(eq(1L), eq("new@email.com"));

        mockMvc.perform(put("/api/clients/email/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Client email updated successfully"));
    }

    @Test
    void shouldCreateClient() throws Exception {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", null, List.of())
        );

        ClientRequest clientRequest = ClientRequest.builder()
                .clientName("Cyber Client")
                .email("client@test.com")
                .build();

        CreateClientRequest request = new CreateClientRequest();
        request.setClient(clientRequest);
        request.setSubscriptions(List.of(1L, 2L));

        CreateClientResponse response =
                new CreateClientResponse(
                        1L,
                        "Cyber Client",
                        "client@test.com",
                        List.of()
                );

        when(clientService.createClient(any(), eq("admin")))
                .thenReturn(response);

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.clientName").value("Cyber Client"))
                .andExpect(jsonPath("$.data.email").value("client@test.com"));
    }
}