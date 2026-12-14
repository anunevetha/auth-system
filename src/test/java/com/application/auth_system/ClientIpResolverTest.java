
package com.application.auth_system;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import org.springframework.mock.web.MockHttpServletRequest;

import com.application.auth_system.location.ClientIpResolver;

class ClientIpResolverTest {

    private static final String CLIENT_IP = "8.8.8.8";
    private static final String PROXY_IP = "10.0.0.1";

    @Test
    void shouldResolveRemoteAddressWhenNoTrustedProxyIsConfigured() {
        ClientIpResolver resolver = new ClientIpResolver("");

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(CLIENT_IP);

        assertEquals(CLIENT_IP, resolver.resolve(request));
    }

    @Test
    void shouldIgnoreForwardedHeaderFromUntrustedProxy() {
        ClientIpResolver resolver = new ClientIpResolver("");

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(PROXY_IP);
        request.addHeader("X-Forwarded-For", CLIENT_IP);

        assertEquals(PROXY_IP, resolver.resolve(request));
    }

    @Test
    void shouldResolveForwardedIpFromTrustedProxy() {
        ClientIpResolver resolver = new ClientIpResolver(PROXY_IP);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(PROXY_IP);
        request.addHeader("X-Forwarded-For", CLIENT_IP);

        assertEquals(CLIENT_IP, resolver.resolve(request));
    }

    @Test
    void shouldUseProxyIpWhenForwardedHeaderIsMissing() {
        ClientIpResolver resolver = new ClientIpResolver(PROXY_IP);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(PROXY_IP);

        assertEquals(PROXY_IP, resolver.resolve(request));
    }

    @Test
    void shouldUseFirstForwardedIpWhenMultipleIpsArePresent() {
        ClientIpResolver resolver = new ClientIpResolver(PROXY_IP);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(PROXY_IP);
        request.addHeader(
                "X-Forwarded-For",
                CLIENT_IP + ", 1.1.1.1, 192.168.1.10"
        );

        assertEquals(CLIENT_IP, resolver.resolve(request));
    }

    @Test
    void shouldRejectMissingRemoteAddress() {
        ClientIpResolver resolver = new ClientIpResolver("");

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> resolver.resolve(request));
    }

    @Test
    void shouldRejectBlankRemoteAddress() {
        ClientIpResolver resolver = new ClientIpResolver("");

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(" ");

        assertThrows(
                IllegalArgumentException.class,
                () -> resolver.resolve(request));
    }
}
