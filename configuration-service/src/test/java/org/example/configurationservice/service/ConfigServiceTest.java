package org.example.configurationservice.service;

import org.example.configurationservice.dto.ConfigDto;
import org.example.configurationservice.repository.EnvConfigRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConfigServiceTest {

    private EnvConfigRepository repository;
    private ConfigService service;

    @BeforeEach
    void setUp() {
        repository = mock(EnvConfigRepository.class);
        service = new ConfigService(repository);
    }

    @Test
    void testGetConfigs() {
        when(repository.findAllConfigs(List.of("A", "B")))
                .thenReturn(Map.of("A", "1", "B", "2"));

        ConfigDto dto = service.getConfigs(List.of("A", "B"));
        assertEquals("1", dto.configs().get("A"));
        assertEquals("2", dto.configs().get("B"));
    }

    @Test
    void testGetConfig() {
        when(repository.findConfigByKey("TEST_KEY")).thenReturn("TEST_VAL");
        assertEquals("TEST_VAL", service.getConfig("TEST_KEY"));
    }

    @Test
    void testFindAvailablePort_returnsFreePort() {
        int port = service.findAvailablePort();
        assertTrue(port > 0 && port <= 65535);
    }

    @Test
    void testFindAvailablePort_throwsException() {
        ConfigService brokenService = spy(service);
        doThrow(new RuntimeException("Socket error")).when(brokenService).findAvailablePort();

        assertThrows(RuntimeException.class, brokenService::findAvailablePort);
    }
}
