package org.example.configurationservice.controller;

import org.example.configurationservice.dto.ConfigDto;
import org.example.configurationservice.dto.PortDto;
import org.example.configurationservice.service.ConfigService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConfigControllerTest {

    private final ConfigService service = mock(ConfigService.class);
    private final ConfigController controller = new ConfigController(service);

    @Test
    void testGetConfigs() {
        when(service.getConfigs(List.of("A", "B")))
                .thenReturn(new ConfigDto(Map.of("A", "1", "B", "2")));

        ResponseEntity<ConfigDto> response = controller.getConfigs("A,B");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("1", response.getBody().configs().get("A"));
    }

    @Test
    void testGetByKey_found() {
        when(service.getConfig("MY_KEY")).thenReturn("MY_VALUE");

        ResponseEntity<String> response = controller.getByKey("MY_KEY");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("MY_VALUE", response.getBody());
    }

    @Test
    void testGetByKey_notFound() {
        when(service.getConfig("UNKNOWN")).thenReturn(null);

        ResponseEntity<String> response = controller.getByKey("UNKNOWN");

        assertEquals(404, response.getStatusCodeValue());
        assertNull(response.getBody());
    }

    @Test
    void testGetAvailablePort() {
        when(service.findAvailablePort()).thenReturn(5555);

        ResponseEntity<PortDto> response = controller.getAvailablePort();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(5555, response.getBody().port());
    }
}
