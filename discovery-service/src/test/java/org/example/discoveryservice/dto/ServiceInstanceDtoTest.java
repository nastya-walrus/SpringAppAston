package org.example.discoveryservice.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ServiceInstanceDtoTest {

    @Test
    void testConstructorAndGetters() {
        ServiceInstanceDto dto = new ServiceInstanceDto("user-service", "localhost", 8080);
        assertEquals("user-service", dto.getServiceName());
        assertEquals("localhost", dto.getHost());
        assertEquals(8080, dto.getPort());
        assertNotNull(dto.getLastHeartbeat());
    }

    @Test
    void testUpdateHeartbeat_changesValue() throws InterruptedException {
        ServiceInstanceDto dto = new ServiceInstanceDto("auth", "127.0.0.1", 9000);
        var first = dto.getLastHeartbeat();
        Thread.sleep(5);
        dto.updateHeartbeat();
        assertTrue(dto.getLastHeartbeat().isAfter(first));
    }

    @Test
    void testHealthUrl() {
        ServiceInstanceDto dto = new ServiceInstanceDto("test", "example.com", 8081);
        assertEquals("http://example.com:8081/health", dto.healthUrl());
    }

    @Test
    void testToString() {
        ServiceInstanceDto dto = new ServiceInstanceDto("svc", "h", 1);
        assertEquals("svc@h:1", dto.toString());
    }
}
