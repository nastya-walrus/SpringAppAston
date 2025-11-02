package org.example.gatewayservice.service;

import org.example.gatewayservice.dto.ServiceInstanceDto;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.*;

class ProxyServiceTest {

    @Test
    void testForward_success() {
        ProxyService svc = new ProxyService("http://registry");
        ServiceInstanceDto dto = new ServiceInstanceDto("svc", "localhost", 8080);
        HttpHeaders headers = new HttpHeaders();

        ResponseEntity<byte[]> result = svc.forward(dto, "/path", HttpMethod.GET, headers, new byte[0]);
        assertNotNull(result);
    }

    @Test
    void testForward_invalidUri() {
        ProxyService svc = new ProxyService("http://registry");
        ServiceInstanceDto dto = new ServiceInstanceDto("svc", "invalid host", 8080);
        HttpHeaders headers = new HttpHeaders();

        ResponseEntity<byte[]> result = svc.forward(dto, "/path", HttpMethod.GET, headers, new byte[0]);
        assertEquals(HttpStatus.BAD_GATEWAY, result.getStatusCode());
    }
}
