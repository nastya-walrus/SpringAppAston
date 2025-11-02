package org.example.discoveryservice.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HealthControllerTest {

    @Test
    void testHealthEndpoint() {
        HealthController controller = new HealthController("discovery-service");
        ResponseEntity<Map<String, Object>> resp = controller.health();

        assertEquals(200, resp.getStatusCodeValue());
        Map<String, Object> body = resp.getBody();
        assertEquals("UP", body.get("status"));
        assertEquals("discovery-service", body.get("service"));
        assertTrue(body.get("timestamp").toString().contains("T"));
    }
}
