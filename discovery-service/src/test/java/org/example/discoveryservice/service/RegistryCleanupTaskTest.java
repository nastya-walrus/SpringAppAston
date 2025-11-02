package org.example.discoveryservice.service;

import org.example.discoveryservice.dto.ServiceInstanceDto;
import org.example.discoveryservice.repository.InMemoryRegistryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class RegistryCleanupTaskTest {

    private InMemoryRegistryRepository repository;
    private RegistryCleanupTask task;
    private ServiceInstanceDto healthyInstance;
    private ServiceInstanceDto failingInstance;

    @BeforeEach
    void setUp() {
        repository = mock(InMemoryRegistryRepository.class);
        task = new RegistryCleanupTask(repository, 5); // deregisterAfterSec = 5s

        healthyInstance = mock(ServiceInstanceDto.class);
        failingInstance = mock(ServiceInstanceDto.class);

        when(healthyInstance.healthUrl()).thenReturn("http://healthy:8080/health");
        when(failingInstance.healthUrl()).thenReturn("http://failing:8080/health");
        when(failingInstance.getLastHeartbeat()).thenReturn(Instant.now().minusSeconds(10));
        when(healthyInstance.getLastHeartbeat()).thenReturn(Instant.now());
    }

    @Test
    void cleanup_doesNothingWhenNoInstances() {
        when(repository.listAll()).thenReturn(Map.of());
        task.cleanup();
        verify(repository, never()).deregister(any());
    }

    @Test
    void cleanup_deregistersWhenUnhealthyAndExpired() {
        when(repository.listAll()).thenReturn(Map.of("svc", List.of(failingInstance)));

        try (MockedConstruction<RestTemplate> ignored = Mockito.mockConstruction(RestTemplate.class,
                (mock, context) -> when(mock.getForEntity(any(String.class), eq(String.class)))
                        .thenThrow(new RestClientException("Connection refused")))) {

            task.cleanup();

            verify(repository, times(1)).deregister(failingInstance);
            verify(failingInstance, never()).updateHeartbeat();
        }
    }

    @Test
    void cleanup_doesNotDeregisterWhenUnhealthyButNotExpired() {
        ServiceInstanceDto instance = mock(ServiceInstanceDto.class);
        when(instance.healthUrl()).thenReturn("http://failing:8080/health");
        when(instance.getLastHeartbeat()).thenReturn(Instant.now().minusSeconds(2));

        when(repository.listAll()).thenReturn(Map.of("svc", List.of(instance)));

        try (MockedConstruction<RestTemplate> ignored = Mockito.mockConstruction(RestTemplate.class,
                (mock, context) -> when(mock.getForEntity(any(String.class), eq(String.class)))
                        .thenThrow(new RestClientException("fail")))) {

            task.cleanup();

            verify(repository, never()).deregister(any());
            verify(instance, never()).updateHeartbeat();
        }
    }

    @Test
    void checkHealth_returnsTrueFor2xx() {
        try (MockedConstruction<RestTemplate> ignored = Mockito.mockConstruction(RestTemplate.class,
                (mock, context) -> when(mock.getForEntity(any(String.class), eq(String.class)))
                        .thenReturn(ResponseEntity.ok("UP")))) {

            // Construct a new task so it uses the mocked RestTemplate
            RegistryCleanupTask localTask = new RegistryCleanupTask(repository, 5);
            boolean result = invokeCheckHealth(localTask, healthyInstance);
            assert(result);
        }
    }

    @Test
    void checkHealth_returnsFalseOnException() {
        try (MockedConstruction<RestTemplate> ignored = Mockito.mockConstruction(RestTemplate.class,
                (mock, context) -> when(mock.getForEntity(any(String.class), eq(String.class)))
                        .thenThrow(new RestClientException("unreachable")))) {

            RegistryCleanupTask localTask = new RegistryCleanupTask(repository, 5);
            boolean result = invokeCheckHealth(localTask, failingInstance);
            assert(!result);
        }
    }

    // --- Helper: use reflection to call private method ---
    private boolean invokeCheckHealth(RegistryCleanupTask task, ServiceInstanceDto dto) {
        try {
            var m = RegistryCleanupTask.class.getDeclaredMethod("checkHealth", ServiceInstanceDto.class);
            m.setAccessible(true);
            return (boolean) m.invoke(task, dto);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
