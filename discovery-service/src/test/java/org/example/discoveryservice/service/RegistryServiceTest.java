package org.example.discoveryservice.service;

import org.example.discoveryservice.dto.ServiceInstanceDto;
import org.example.discoveryservice.repository.InMemoryRegistryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RegistryServiceTest {

    private InMemoryRegistryRepository repo;
    private RegistryService service;

    @BeforeEach
    void setUp() {
        repo = mock(InMemoryRegistryRepository.class);
        service = new RegistryService(repo);
    }

    @Test
    void register_delegatesToRepository() {
        ServiceInstanceDto instance = new ServiceInstanceDto("user-service", "localhost", 8080);
        service.register(instance);
        verify(repo, times(1)).register(instance);
    }

    @Test
    void deregister_delegatesToRepository() {
        ServiceInstanceDto instance = new ServiceInstanceDto("user-service", "localhost", 8080);
        service.deregister(instance);
        verify(repo, times(1)).deregister(instance);
    }

    @Test
    void list_returnsListFromRepository() {
        ServiceInstanceDto i1 = new ServiceInstanceDto("svc", "h1", 1111);
        ServiceInstanceDto i2 = new ServiceInstanceDto("svc", "h2", 2222);
        List<ServiceInstanceDto> expected = List.of(i1, i2);

        when(repo.list("svc")).thenReturn(expected);

        List<ServiceInstanceDto> result = service.list("svc");

        assertSame(expected, result, "Should return the exact list from repository");
        verify(repo, times(1)).list("svc");
    }

    @Test
    void list_returnsEmptyListWhenNone() {
        when(repo.list("missing")).thenReturn(List.of());
        List<ServiceInstanceDto> res = service.list("missing");
        assertNotNull(res);
        assertTrue(res.isEmpty());
        verify(repo).list("missing");
    }

    @Test
    void listAll_returnsMapFromRepository() {
        ServiceInstanceDto a = new ServiceInstanceDto("a", "h", 1);
        ServiceInstanceDto b = new ServiceInstanceDto("b", "h", 2);
        Map<String, List<ServiceInstanceDto>> expected = Map.of(
                "a", List.of(a),
                "b", List.of(b)
        );

        when(repo.listAll()).thenReturn(expected);

        Map<String, List<ServiceInstanceDto>> actual = service.listAll();

        assertEquals(expected, actual);
        verify(repo, times(1)).listAll();
    }

    @Test
    void resolve_returnsOptionalWhenPresent() {
        ServiceInstanceDto instance = new ServiceInstanceDto("svc", "host", 1234);
        when(repo.resolve("svc")).thenReturn(Optional.of(instance));

        Optional<ServiceInstanceDto> result = service.resolve("svc");

        assertTrue(result.isPresent());
        assertEquals(instance, result.get());
        verify(repo).resolve("svc");
    }

    @Test
    void resolve_returnsEmptyOptionalWhenMissing() {
        when(repo.resolve("unknown")).thenReturn(Optional.empty());

        Optional<ServiceInstanceDto> result = service.resolve("unknown");

        assertTrue(result.isEmpty());
        verify(repo).resolve("unknown");
    }
}
