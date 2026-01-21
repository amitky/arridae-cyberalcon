package com.cyberalcon.client_management.client_module.service;

import com.cyberalcon.auth.login.repository.UserAccountRepository;
import com.cyberalcon.client_management.client_module.dto.*;
import com.cyberalcon.client_management.client_module.entity.Client;
import com.cyberalcon.client_management.client_module.repository.ClientRepository;
import com.cyberalcon.client_management.client_module.service.impl.ClientServiceImpl;
import com.cyberalcon.client_management.subscription_module.dto.ClientSubscriptionWithModulesResponse;
import com.cyberalcon.client_management.subscription_module.entity.ClientSubscription;
import com.cyberalcon.client_management.subscription_module.repository.ClientSubSubscriptionLinkRepository;
import com.cyberalcon.client_management.subscription_module.repository.ClientSubscriptionRepository;
import com.cyberalcon.client_management.subscription_module.repository.SubscriptionSubModuleRepository;
import com.cyberalcon.client_management.subscription_module.service.SubscriptionService;
import com.cyberalcon.exception.BusinessException;
import com.cyberalcon.resetpassword.service.EmailService;
import com.cyberalcon.user_management.dto.DeactivationSource;
import com.cyberalcon.user_management.dto.PagedResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private UserAccountRepository userAccountRepository;
    @Mock
    private ClientSubscriptionRepository clientSubscriptionRepository;
    @Mock
    private SubscriptionSubModuleRepository subscriptionSubModuleRepository;
    @Mock
    private ClientSubSubscriptionLinkRepository clientSubSubscriptionLinkRepository;
    @Mock
    private SubscriptionService subscriptionService;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client client;

    @BeforeEach
    void setup() {
        client = new Client();
        client.setId(1L);
        client.setName("Cyber Client");
        client.setEmail("client@test.com");
        client.setEnable(true);
    }

    @Test
    void shouldGetAllClients() {

        ClientResponse response =
                new ClientResponse(1L, "Cyber Client", "client@test.com", true, null);

        when(clientRepository.findAllClients())
                .thenReturn(List.of(response));

        List<ClientResponse> result = clientService.getAllClients();

        assertEquals(1, result.size());
        assertEquals("Cyber Client", result.get(0).getClientName());
    }

    @Test
    void shouldSearchClientsWithPagination() {

        ClientResponse response =
                new ClientResponse(1L, "Cyber Client", "client@test.com", true, null);

        Page<ClientResponse> page =
                new PageImpl<>(List.of(response), PageRequest.of(0, 10), 1);

        when(clientRepository.searchClients(any(), any(), any()))
                .thenReturn(page);

        PagedResponse<ClientResponse> result =
                clientService.getAllClients("Cyber", true, 0, 10);

        assertEquals(1, result.getContent().size());
    }

    @Test
    void shouldDeactivateClient() {

        when(clientRepository.findById(1L))
                .thenReturn(Optional.of(client));

        when(userAccountRepository.deactivateUsersByClientId(
                eq(1L), eq(DeactivationSource.CLIENT_INACTIVE)))
                .thenReturn(3);

        clientService.deactivateClient(1L);

        assertFalse(client.isEnable());
        verify(clientRepository).save(client);
    }

    @Test
    void shouldActivateClient() {

        client.setEnable(false);

        when(clientRepository.findById(1L))
                .thenReturn(Optional.of(client));

        when(userAccountRepository.activateUsersDeactivatedByClient(1L))
                .thenReturn(2);

        clientService.activateClient(1L);

        assertTrue(client.isEnable());
        verify(clientRepository).save(client);
    }

    @Test
    void shouldUpdateClientEmail() {

        when(clientRepository.findById(1L))
                .thenReturn(Optional.of(client));

        when(clientRepository.existsByEmail("new@email.com"))
                .thenReturn(false);

        clientService.updateClientEmail(1L, "new@email.com");

        assertEquals("new@email.com", client.getEmail());
        verify(clientRepository).save(client);
    }

    @Test
    void shouldThrowWhenUpdatingWithSameEmail() {

        when(clientRepository.findById(1L))
                .thenReturn(Optional.of(client));

        assertThrows(BusinessException.class,
                () -> clientService.updateClientEmail(1L, "client@test.com"));
    }

    @Test
    void shouldCreateClientSuccessfully() {

        ClientRequest clientRequest = ClientRequest.builder()
                .clientName("Cyber Client")
                .email("client@test.com")
                .build();

        CreateClientRequest request = new CreateClientRequest();
        request.setClient(clientRequest);
        request.setSubscriptions(List.of(10L));

        when(clientRepository.existsByName(any())).thenReturn(false);
        when(clientRepository.existsByEmail(any())).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenReturn(client);
        when(subscriptionSubModuleRepository.findSubModuleIdsBySubscriptionId(10L))
                .thenReturn(List.of(100L));

        when(subscriptionService.getClientSubscriptionsWithModules(1L))
                .thenReturn(
                        List.of(
                                new ClientSubscriptionWithModulesResponse(
                                        10L,
                                        "SUB_BASIC",
                                        "Basic Subscription",
                                        "https://subscription.url",
                                        List.of() // empty sub-modules
                                )
                        )
                );


        CreateClientResponse response =
                clientService.createClient(request, "admin");

        assertNotNull(response);
        assertEquals("Cyber Client", response.getClientName());

        verify(emailService, times(1))
                .sendClientOnboardingEmail(any(), any(), any());
    }

    @Test
    void shouldFailWhenClientNameExists() {

        ClientRequest clientRequest = ClientRequest.builder()
                .clientName("Cyber Client")
                .email("client@test.com")
                .build();

        CreateClientRequest request = new CreateClientRequest();
        request.setClient(clientRequest);
        request.setSubscriptions(List.of(1L));

        when(clientRepository.existsByName("Cyber Client"))
                .thenReturn(true);

        assertThrows(BusinessException.class,
                () -> clientService.createClient(request, "admin"));
    }
}
