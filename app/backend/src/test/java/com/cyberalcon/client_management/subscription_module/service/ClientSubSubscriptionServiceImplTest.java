package com.cyberalcon.client_management.subscription_module.service;

import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionResponse;
import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionUrlRequest;
import com.cyberalcon.client_management.subscription_module.dto.SubSubscriptionUrlResponse;
import com.cyberalcon.client_management.subscription_module.repository.ClientSubSubscriptionLinkRepository;
import com.cyberalcon.client_management.subscription_module.repository.SubSubscriptionRepository;
import com.cyberalcon.client_management.subscription_module.service.impl.ClientSubSubscriptionServiceImpl;
import com.cyberalcon.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientSubSubscriptionServiceImplTest {

    @Mock
    private ClientSubSubscriptionLinkRepository repository;

    @Mock
    private SubSubscriptionRepository subSubscriptionRepository;

    @InjectMocks
    private ClientSubSubscriptionServiceImpl service;


    @Test
    void shouldReturnSubSubscriptionsSuccessfully() {

        SubSubscriptionResponse response =
                new SubSubscriptionResponse(
                        1L,
                        "SUB_MOD_1",
                        "Module One",
                        "icon",
                        "description",
                        "https://url"
                );

        when(repository.findClientSubSubscriptions(10L, "SUB_BASIC"))
                .thenReturn(List.of(response));

        List<SubSubscriptionResponse> result =
                service.getSubSubscriptions(10L, "SUB_BASIC");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("SUB_MOD_1", result.get(0).getCode());

        verify(repository, times(1))
                .findClientSubSubscriptions(10L, "SUB_BASIC");
    }

    @Test
    void shouldReturnEmptyListWhenNoSubSubscriptionsFound() {

        when(repository.findClientSubSubscriptions(10L, "SUB_BASIC"))
                .thenReturn(List.of());

        List<SubSubscriptionResponse> result =
                service.getSubSubscriptions(10L, "SUB_BASIC");

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(repository, times(1))
                .findClientSubSubscriptions(10L, "SUB_BASIC");
    }

    // ---------------- getExternalUrl ----------------

    @Test
    void shouldReturnExternalUrlSuccessfully() {

        SubSubscriptionUrlRequest request = new SubSubscriptionUrlRequest();
        request.setSubSubscriptionId(101L);
        request.setSubscriptionCode("SUB_BASIC");
        request.setSubSubscriptionCode("SUB_MOD_1");

        when(subSubscriptionRepository.externalUrl(
                "SUB_BASIC",
                "SUB_MOD_1",
                101L
        )).thenReturn(Optional.of("https://external.url"));

        SubSubscriptionUrlResponse response =
                service.getExternalUrl(request);

        assertNotNull(response);
        assertEquals(101L, response.getSubSubscriptionId());
        assertEquals("SUB_BASIC", response.getSubscriptionCode());
        assertEquals("SUB_MOD_1", response.getSubSubscriptionCode());
        assertEquals("https://external.url", response.getExternalUrl());

        verify(subSubscriptionRepository, times(1))
                .externalUrl("SUB_BASIC", "SUB_MOD_1", 101L);
    }

    @Test
    void shouldThrowExceptionWhenExternalUrlNotFound() {

        SubSubscriptionUrlRequest request = new SubSubscriptionUrlRequest();
        request.setSubSubscriptionId(101L);
        request.setSubscriptionCode("SUB_BASIC");
        request.setSubSubscriptionCode("SUB_MOD_1");

        when(subSubscriptionRepository.externalUrl(
                anyString(),
                anyString(),
                anyLong()
        )).thenReturn(Optional.empty());

        BusinessException exception =
                assertThrows(
                        BusinessException.class,
                        () -> service.getExternalUrl(request)
                );

        assertEquals(
                "Invalid subscription or sub-subscription mapping",
                exception.getMessage()
        );

        verify(subSubscriptionRepository, times(1))
                .externalUrl("SUB_BASIC", "SUB_MOD_1", 101L);
    }
}
