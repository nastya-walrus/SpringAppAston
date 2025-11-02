package org.example.discoveryservice.repository;

import org.example.discoveryservice.dto.ServiceInstanceDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRegistryRepositoryTest {

    private InMemoryRegistryRepository repo;

    @BeforeEach
    void setUp() {
        repo = new InMemoryRegistryRepository();
    }

    @Test
    void testRegisterAndList() {
        ServiceInstanceDto s1 = new ServiceInstanceDto("user", "localhost", 8080);
        repo.register(s1);

        List<ServiceInstanceDto> list = repo.list("user");
        assertEquals(1, list.size());
        assertEquals("user", list.get(0).getServiceName());
    }

    @Test
    void testDeregister_removesService() {
        ServiceInstanceDto s1 = new ServiceInstanceDto("user", "localhost", 8080);
        repo.register(s1);
        repo.deregister(s1);

        assertTrue(repo.list("user").isEmpty());
    }

    @Test
    void testListAll_returnsMap() {
        repo.register(new ServiceInstanceDto("a", "1", 1));
        repo.register(new ServiceInstanceDto("b", "2", 2));

        Map<String, List<ServiceInstanceDto>> all = repo.listAll();
        assertEquals(2, all.size());
    }

    @Test
    void testResolve_returnsOptional() {
        ServiceInstanceDto s1 = new ServiceInstanceDto("x", "localhost", 1111);
        repo.register(s1);
        assertTrue(repo.resolve("x").isPresent());
    }

    @Test
    void testResolve_emptyOptionalWhenNoInstances() {
        assertTrue(repo.resolve("unknown").isEmpty());
    }
}
