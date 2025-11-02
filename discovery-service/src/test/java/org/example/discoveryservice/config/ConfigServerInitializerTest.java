package org.example.discoveryservice.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.Profiles;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConfigServerInitializerTest {

    private ConfigServerInitializer initializer;
    private ConfigurableEnvironment env;
    private MutablePropertySources sources;

    @BeforeEach
    void setUp() {
        initializer = new ConfigServerInitializer();
        env = mock(ConfigurableEnvironment.class);
        sources = new MutablePropertySources();
        when(env.getPropertySources()).thenReturn(sources);
    }

    @Test
    void testGetOrder_isHighestPrecedence() {
        assertEquals(Integer.MIN_VALUE, initializer.getOrder());
    }

    @Test
    void testInitialize_skipsWhenProfileInactive() {
        when(env.acceptsProfiles(Profiles.of("config-server"))).thenReturn(false);
        var context = mock(org.springframework.context.ConfigurableApplicationContext.class);
        when(context.getEnvironment()).thenReturn(env);

        initializer.initialize(context);

        // No sources added
        assertEquals(0, sources.size());
    }

    @Test
    void testParseConfigs_validJson() {
        String json = "{\"configs\":{\"a\":\"1\",\"b\":\"2\"}}";
        var result = invokeParseConfigs(json);
        assertEquals(Map.of("a", "1", "b", "2"), result);
    }

    @Test
    void testParseConfigs_emptyJson_returnsEmptyMap() {
        var result = invokeParseConfigs("{}");
        assertTrue(result.isEmpty());
    }

    @Test
    void testParseConfigs_invalidJson_returnsEmptyMap() {
        var result = invokeParseConfigs("not-json");
        assertTrue(result.isEmpty());
    }

    private Map<String, Object> invokeParseConfigs(String json) {
        try {
            var m = ConfigServerInitializer.class.getDeclaredMethod("parseConfigs", String.class);
            m.setAccessible(true);
            //noinspection unchecked
            return (Map<String, Object>) m.invoke(initializer, json);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
