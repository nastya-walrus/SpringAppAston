package org.example.gatewayservice.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.gatewayservice.service.ProxyGatewayFacade;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GatewayControllerTest {

    @Test
    void testProxy_delegatesToFacade() throws Exception {
        ProxyGatewayFacade facade = mock(ProxyGatewayFacade.class);
        GatewayController controller = new GatewayController(facade);
        HttpServletRequest request = mock(HttpServletRequest.class);

        ResponseEntity<byte[]> expected = ResponseEntity.ok("ok".getBytes());
        when(facade.handleProxyRequest("user", request)).thenReturn(expected);

        ResponseEntity<byte[]> result = controller.proxy("user", request);
        assertEquals(expected, result);
    }
}
