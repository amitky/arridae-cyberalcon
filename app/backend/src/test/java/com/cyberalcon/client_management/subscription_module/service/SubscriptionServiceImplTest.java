package com.cyberalcon.client_management.subscription_module.service;

import com.cyberalcon.client_management.subscription_module.dto.*;
import com.cyberalcon.client_management.subscription_module.repository.ClientSubSubscriptionLinkRepository;
import com.cyberalcon.client_management.subscription_module.repository.SubscriptionRepository;
import com.cyberalcon.client_management.subscription_module.repository.SubscriptionSubModuleRepository;
import com.cyberalcon.client_management.subscription_module.service.impl.SubscriptionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class SubscriptionServiceImplTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private ClientSubSubscriptionLinkRepository subSubscriptionRepository;

    @Mock
    private SubscriptionSubModuleRepository subscriptionSubModuleRepository;

    @InjectMocks
    private SubscriptionServiceImpl service;

    @Test
    void shouldReturnSubscriptionsWithModulesSuccessfully() {

        ClientSubscriptionResponse subscription =
                new ClientSubscriptionResponse(
                        1L,
                        "SUB_BASIC",
                        "Basic Subscription",
                        "https://subscription.url"
                );

        SubSubscriptionResponse sub =
                new SubSubscriptionResponse(
                        10L,
                        "SUB_MOD_1",
                        "Module One",
                        "icon",
                        "description",
                        "https://module.url"
                );

        when(subscriptionRepository.findSubscriptionsByClientId(10L))
                .thenReturn(List.of(subscription));

        when(subSubscriptionRepository.findSubSubscriptions(10L, 1L))
                .thenReturn(List.of(sub));

        List<ClientSubscriptionWithModulesResponse> result =
                service.getClientSubscriptionsWithModules(10L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("SUB_BASIC", result.get(0).getSubscriptionCode());
        assertEquals(1, result.get(0).getSubSubscriptions().size());

        verify(subscriptionRepository).findSubscriptionsByClientId(10L);
        verify(subSubscriptionRepository).findSubSubscriptions(10L, 1L);
    }

    @Test
    void shouldReturnEmptyListWhenNoSubscriptionsFound() {

        when(subscriptionRepository.findSubscriptionsByClientId(10L))
                .thenReturn(List.of());

        List<ClientSubscriptionWithModulesResponse> result =
                service.getClientSubscriptionsWithModules(10L);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(subscriptionRepository).findSubscriptionsByClientId(10L);
        verifyNoInteractions(subSubscriptionRepository);
    }

    @Test
    void shouldReturnClientSubscriptionsSuccessfully() {

        ClientSubscriptionResponse subscription =
                new ClientSubscriptionResponse(
                        1L,
                        "SUB_BASIC",
                        "Basic Subscription",
                        "https://subscription.url"
                );

        when(subscriptionRepository.findSubscriptionsByClientId(10L))
                .thenReturn(List.of(subscription));

        List<ClientSubscriptionResponse> result =
                service.getClientSubscriptions(10L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("SUB_BASIC", result.get(0).getCode());

        verify(subscriptionRepository).findSubscriptionsByClientId(10L);
    }

    @Test
    void shouldReturnEmptyListWhenClientHasNoSubscriptions() {

        when(subscriptionRepository.findSubscriptionsByClientId(10L))
                .thenReturn(List.of());

        List<ClientSubscriptionResponse> result =
                service.getClientSubscriptions(10L);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(subscriptionRepository).findSubscriptionsByClientId(10L);
    }

    @Test
    void shouldReturnSubscriptionsWithSubModulesForDropdown() {

        SubscriptionDropdownResponse subscription =
                new SubscriptionDropdownResponse(
                        1L,
                        "SUB_BASIC",
                        "Basic Subscription"
                );

        SubSubscriptionDropdownResponse sub =
                new SubSubscriptionDropdownResponse(
                        10L,
                        "SUB_MOD_1",
                        "Module One"
                );

        when(subscriptionRepository.findAllForDropdown())
                .thenReturn(List.of(subscription));

        when(subscriptionSubModuleRepository.findSubModulesForDropdown(1L))
                .thenReturn(List.of(sub));

        List<SubscriptionWithSubModulesDropdownResponse> result =
                service.getSubscriptionsWithSubModulesForDropdown();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("SUB_BASIC", result.get(0).getCode());
        assertEquals(1, result.get(0).getSubSubscriptions().size());

        verify(subscriptionRepository).findAllForDropdown();
        verify(subscriptionSubModuleRepository).findSubModulesForDropdown(1L);
    }
}
