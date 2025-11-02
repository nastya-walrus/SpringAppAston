package org.example.configurationservice.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.Environment;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EnvConfigRepositoryTest {

    private Environment environment;
    private EnvConfigRepository repository;

    @BeforeEach
    void setUp() {
        environment = mock(Environment.class);
        repository = new EnvConfigRepository(environment);
    }

    @Test
    void testFindAllConfigs_returnsValues() {
        when(environment.getProperty("KEY1", String.class)).thenReturn("VAL1");
        when(environment.getProperty("KEY2", String.class)).thenReturn(null);

        Map<String, String> result = repository.findAllConfigs(List.of("KEY1", "KEY2"));

        assertEquals(2, result.size());
        assertEquals("VAL1", result.get("KEY1"));
        assertEquals("", result.get("KEY2"));
    }

    @Test
    void testFindConfigByKey_returnsValue() {
        when(environment.getProperty("PORT")).thenReturn("8080");
        assertEquals("8080", repository.findConfigByKey("PORT"));
    }

    @Test
    void testFindConfigByKey_returnsNull() {
        when(environment.getProperty("MISSING")).thenReturn(null);
        assertNull(repository.findConfigByKey("MISSING"));
    }
}
