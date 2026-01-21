package com.cyberalcon.auth.audit.utils;

import com.cyberalcon.auth.audit.utils.RequestUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class RequestUtilsTest {

    @Test
    void shouldReturnFirstValueFromXForwardedFor() {

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);

        when(request.getHeader("X-Forwarded-For"))
                .thenReturn("10.0.0.1, 20.0.0.2");
        when(request.getHeader("X-Real-IP"))
                .thenReturn(null);
        when(request.getRemoteAddr())
                .thenReturn("127.0.0.1");

        String ip = RequestUtils.getClientIp(request);

        assertThat(ip).isEqualTo("10.0.0.1");
    }

    @Test
    void shouldUseXRealIpWhenNoForwardedFor() {

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);

        when(request.getHeader("X-Forwarded-For"))
                .thenReturn(null);
        when(request.getHeader("X-Real-IP"))
                .thenReturn("192.168.1.5");
        when(request.getRemoteAddr())
                .thenReturn("127.0.0.1");

        String ip = RequestUtils.getClientIp(request);

        assertThat(ip).isEqualTo("192.168.1.5");
    }

    @Test
    void shouldFallbackToRemoteAddrWhenNoHeadersPresent() {

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);

        when(request.getHeader("X-Forwarded-For"))
                .thenReturn(null);
        when(request.getHeader("X-Real-IP"))
                .thenReturn(null);
        when(request.getRemoteAddr())
                .thenReturn("127.0.0.1");

        String ip = RequestUtils.getClientIp(request);

        assertThat(ip).isEqualTo("127.0.0.1");
    }

    @Test
    void shouldReturnUserAgentWhenPresent() {

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);

        when(request.getHeader("User-Agent"))
                .thenReturn("Mozilla/Chrome");

        String device = RequestUtils.getClientDevice(request);

        assertThat(device).isEqualTo("Mozilla/Chrome");
    }

    @Test
    void shouldReturnUnknownWhenUserAgentMissing() {

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);

        when(request.getHeader("User-Agent"))
                .thenReturn(null);

        String device = RequestUtils.getClientDevice(request);

        assertThat(device).isEqualTo("UNKNOWN");
    }
}
