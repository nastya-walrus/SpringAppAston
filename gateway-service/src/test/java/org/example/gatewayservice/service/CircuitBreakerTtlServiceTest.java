package org.example.gatewayservice.service;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CircuitBreakerTtlServiceTest {

    @Test
    void testIsRequestTooOld_missingHeader() {
        CircuitBreakerTtlService service = new CircuitBreakerTtlService(5000, 1500);
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getHeader("X-Request-Timestamp")).thenReturn(null);
        assertFalse(service.isRequestTooOld(req));
    }

    @Test
    void testIsRequestTooOld_invalidHeader() {
        CircuitBreakerTtlService service = new CircuitBreakerTtlService(5000, 1500);
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getHeader("X-Request-Timestamp")).thenReturn("notANumber");
        assertFalse(service.isRequestTooOld(req));
    }

    @Test
    void testIsRequestTooOld_oldRequest() {
        CircuitBreakerTtlService service = new CircuitBreakerTtlService(1000, 1500);
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getHeader("X-Request-Timestamp")).thenReturn(String.valueOf(System.currentTimeMillis() - 10_000));
        assertTrue(service.isRequestTooOld(req));
    }

    @Test
    void testIsRequestTooOld_recentRequest() {
        CircuitBreakerTtlService service = new CircuitBreakerTtlService(5000, 1500);
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getHeader("X-Request-Timestamp")).thenReturn(String.valueOf(System.currentTimeMillis()));
        assertFalse(service.isRequestTooOld(req));
    }

    @Test
    void testSimulateRandomDelay_noError() {
        CircuitBreakerTtlService service = new CircuitBreakerTtlService(5000, 10);
        assertDoesNotThrow(service::simulateRandomDelay);
    }

    @Test
    void testSimulateRandomDelay_disabled() {
        CircuitBreakerTtlService service = new CircuitBreakerTtlService(5000, 0);
        assertDoesNotThrow(service::simulateRandomDelay);
    }
}
