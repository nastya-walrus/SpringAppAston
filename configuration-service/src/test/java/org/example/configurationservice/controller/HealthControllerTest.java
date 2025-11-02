package org.example.configurationservice.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HealthControllerTest {

    @Test
    void testHealth() {
        HealthController controller = new HealthController("config-service");
        ResponseEntity<Map<String, Object>> response = controller.health();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("UP", response.getBody().get("status"));
        assertEquals("config-service", response.getBody().get("service"));
        assertTrue(response.getBody().get("timestamp").toString().contains("T")); // ISO format
    }
}
