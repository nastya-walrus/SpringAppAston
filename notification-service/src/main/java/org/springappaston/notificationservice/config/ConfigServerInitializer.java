package org.springappaston.notificationservice.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.Profiles;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Collections;
import java.util.Map;

/**
 * ApplicationContextInitializer that fetches property keys from remote configuration server and
 * injects them as a MapPropertySource with highest precedence when the profile 'config-server' is active.
 */
public class ConfigServerInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext>, Ordered {

    private static final String PROPERTY_PREFIX = "config.server.";
    private static final String PROPERTY_URL = PROPERTY_PREFIX + "url";
    private static final String PROPERTY_KEYS = PROPERTY_PREFIX + "keys";
    private static final String PROPERTY_USE_AVAILABLE_PORT = PROPERTY_PREFIX + "use-available-port";

    private static final String DEFAULT_CONFIG_SERVER_URL = "http://localhost:8080";
    private static final String CONFIGS_PATH = "configs";
    private static final String AVAILABLE_PORT_PATH = "configs/available-port";

    private static final String REMOTE_SOURCE = "remoteConfigServer";
    private static final String PORT_SOURCE = "assignedServerPort";

    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        var env = context.getEnvironment();
        if (!env.acceptsProfiles(Profiles.of("config-server"))) {
            // Я использую System.out.println потому, что логгеры еще не инициализированы в данный момент
            // Сервер конфигураций может также настраивать логгирование, поэтому такой порядок инициализации корректен
            System.out.println("Config-server profile not active, skipping remote configuration.");
            return;
        }

        String baseUrl = env.getProperty(PROPERTY_URL, DEFAULT_CONFIG_SERVER_URL);
        System.out.printf("Loading configuration from configuration-server %s %n", baseUrl);
        String keysCsv = env.getProperty(PROPERTY_KEYS, "");
        System.out.printf("Properties %s will be loaded from configuration-server %n", keysCsv);
        if (!keysCsv.isBlank()) fetchAndInjectConfigs(baseUrl, keysCsv, env);

        if (Boolean.parseBoolean(env.getProperty(PROPERTY_USE_AVAILABLE_PORT, "true"))) {
            assignAvailablePort(baseUrl, env);
        }

        System.out.printf("Loading configuration from configuration-server %s %n completed", baseUrl);
    }

    private void fetchAndInjectConfigs(String baseUrl, String keysCsv, ConfigurableEnvironment env) {
        try {
            URI uri = buildUri(baseUrl, CONFIGS_PATH, "keys", keysCsv);
            String json = rest.getForObject(uri, String.class);
            Map<String, Object> configs = parseConfigs(json);
            if (configs == null || configs.isEmpty()) {
                System.out.printf("No configs returned from %s %n", uri);
                return;
            }
            env.getPropertySources().addFirst(new MapPropertySource(REMOTE_SOURCE, configs));
            System.out.printf("Injected %s remote properties %n", configs.size());
        } catch (Exception e) {
            System.err.printf("Failed to fetch configs: %s %n", e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private void assignAvailablePort(String baseUrl, ConfigurableEnvironment env) {
        try {
            URI uri = buildUri(baseUrl, AVAILABLE_PORT_PATH, null, null);
            String json = rest.getForObject(uri, String.class);
            Integer port = parsePort(json);
            if (port == null || port <= 0) {
                System.out.printf("Invalid port from config server at %s %n", uri);
                return;
            }
            Map<String, Object> map = Map.of("server.port", String.valueOf(port));
            env.getPropertySources().addFirst(new MapPropertySource(PORT_SOURCE, map));
            System.out.printf("Injected server.port=%s %n",port);
        } catch (Exception e) {
            System.err.printf("Failed to obtain available port: %s %n", e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private URI buildUri(String base, String path, String paramKey, String paramValue) {
        UriComponentsBuilder b = UriComponentsBuilder.fromUriString(base).path(path);
        if (paramKey != null && paramValue != null) b.queryParam(paramKey, paramValue);
        return b.build().toUri();
    }

    private Map<String, Object> parseConfigs(String json) {
        if (json == null) return Collections.emptyMap();
        try {
            Map<String, Object> root = mapper.readValue(json, new TypeReference<>() {
            });
            Object cfg = root.get("configs");
            if (cfg == null) return Collections.emptyMap();
            return mapper.convertValue(cfg, new TypeReference<>() {
            });
        } catch (Exception e) {
            System.err.printf("Failed to parse configs JSON: %s %n", e.getMessage());
            e.printStackTrace();
            return Collections.emptyMap();
        }
    }

    private Integer parsePort(String json) {
        if (json == null) return null;
        try {
            Map<String, Object> root = mapper.readValue(json, new TypeReference<>() {
            });
            Object portObj = root.get("port");
            if (portObj instanceof Number) return ((Number) portObj).intValue();
            if (portObj instanceof String) return Integer.parseInt((String) portObj);
            return null;
        } catch (Exception e) {
            System.err.printf("Failed to parse port JSON:  %s %n", e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
