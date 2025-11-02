package org.example.gatewayservice.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HealthControllerTest {

    @Test
    void testHealthReturnsUp() {
        HealthController ctrl = new HealthController("gateway-service");
        ResponseEntity<Map<String, Object>> resp = ctrl.health();

        assertEquals(200, resp.getStatusCodeValue());
        assertEquals("UP", resp.getBody().get("status"));
        assertEquals("gateway-service", resp.getBody().get("service"));
        assertNotNull(resp.getBody().get("timestamp"));
    }
}
