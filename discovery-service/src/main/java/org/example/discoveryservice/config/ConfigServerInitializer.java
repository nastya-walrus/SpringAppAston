package org.example.discoveryservice.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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

    private static final String PREFIX = "config.server.";
    private static final String URL = PREFIX + "url";
    private static final String KEYS = PREFIX + "keys";

    private static final String DEFAULT_URL = "http://localhost:8080";
    private static final String CONFIGS_PATH = "configs";
    private static final String CONFIG_SINGLE_PATH = "configs";

    private static final String SRC_REMOTE = "remoteConfigServer";
    private static final String SRC_PORT = "assignedServerPort";
    private static final String DISCOVERY_PORT_KEY = "discovery.service.port";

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

        String base = env.getProperty(URL, DEFAULT_URL);
        String keysCsv = env.getProperty(KEYS, "");

        if (!keysCsv.isBlank()) loadRemoteConfigs(base, keysCsv, env);
        loadDiscoveryPort(base, env);
    }

    private void loadRemoteConfigs(String base, String keysCsv, ConfigurableEnvironment env) {
        try {
            URI uri = UriComponentsBuilder.fromUriString(base).pathSegment(CONFIGS_PATH).queryParam("keys", keysCsv).build().toUri();

            String json = rest.getForObject(uri, String.class);
            Map<String, Object> configs = parseConfigs(json);
            if (configs.isEmpty()) {
                System.out.println("No remote configs found at " + uri);
                return;
            }
            env.getPropertySources().addFirst(new MapPropertySource(SRC_REMOTE, configs));
            System.out.printf("Loaded %s remote configs from %s %n", configs.size(), base);
        } catch (Exception e) {
            System.err.println("Failed to load remote configs: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadDiscoveryPort(String base, ConfigurableEnvironment env) {
        try {
            URI uri = new URI("%s/%s/%s".formatted(base, CONFIG_SINGLE_PATH, DISCOVERY_PORT_KEY));
            Integer port = rest.getForObject(uri, Integer.class);

            if (port == null || port <= 0) {
                System.out.println("Invalid DISCOVERY_SERVICE_PORT from " + uri);
                return;
            }

            Map<String, Object> map = Map.of("server.port", String.valueOf(port));
            env.getPropertySources().addFirst(new MapPropertySource(SRC_PORT, map));
            System.out.println("Injected discovery service port=" + port);
        } catch (Exception e) {
            System.err.println("Failed to get discovery service port: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Map<String, Object> parseConfigs(String json) {
        if (json == null) return Collections.emptyMap();
        try {
            Map<String, Object> root = mapper.readValue(json, new TypeReference<>() {
            });
            Object cfg = root.get("configs");
            return cfg == null ? Collections.emptyMap() : mapper.convertValue(cfg, new TypeReference<>() {
            });
        } catch (Exception e) {
            System.err.println("Failed to parse configs JSON: " + e.getMessage());
            e.printStackTrace();
            return Collections.emptyMap();
        }
    }

    private Integer parsePort(String json) {
        if (json == null) return null;
        try {
            Map<String, Object> root = mapper.readValue(json, new TypeReference<>() {
            });
            Object value = root.get("port");
            if (value instanceof Number n) return n.intValue();
            if (value instanceof String s) return Integer.parseInt(s);
            return null;
        } catch (Exception e) {
            System.err.println("Failed to parse port JSON: " + e.getMessage());
            e.printStackTrace();
            ;
            return null;
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
