package org.example.discoveryservice.controller;

import org.example.discoveryservice.dto.ServiceInstanceDto;
import org.example.discoveryservice.service.RegistryService;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RegistryControllerTest {

    private final RegistryService service = mock(RegistryService.class);
    private final RegistryController controller = new RegistryController(service);

    @Test
    void testRegister() {
        ServiceInstanceDto dto = new ServiceInstanceDto("a", "h", 1);
        ResponseEntity<Void> response = controller.register(dto);
        verify(service).register(dto);
        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    void testDeregister() {
        ServiceInstanceDto dto = new ServiceInstanceDto("a", "h", 1);
        ResponseEntity<Void> response = controller.deregister(dto);
        verify(service).deregister(dto);
        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    void testList() {
        when(service.list("svc")).thenReturn(List.of());
        ResponseEntity<?> resp = controller.list("svc");
        assertEquals(200, resp.getStatusCodeValue());
    }

    @Test
    void testAll() {
        when(service.listAll()).thenReturn(Map.of());
        ResponseEntity<Map<String, List<ServiceInstanceDto>>> resp = controller.all();
        assertEquals(200, resp.getStatusCodeValue());
    }

    @Test
    void testResolve_found() {
        var dto = new ServiceInstanceDto("svc", "h", 1);
        when(service.resolve("svc")).thenReturn(Optional.of(dto));

        ResponseEntity<ServiceInstanceDto> resp = controller.resolve("svc");
        assertEquals(200, resp.getStatusCodeValue());
        assertEquals(dto, resp.getBody());
    }

    @Test
    void testResolve_notFound() {
        when(service.resolve("svc")).thenReturn(Optional.empty());

        ResponseEntity<ServiceInstanceDto> resp = controller.resolve("svc");
        assertEquals(404, resp.getStatusCodeValue());
    }
}
