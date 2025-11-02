package org.example.configurationservice.repository;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Repository
public class EnvConfigRepository {

    private final Environment environment;

    public EnvConfigRepository(Environment environment) {
        this.environment = environment;
    }

    /**
     * Return all requested environment variables.
     * For safe use need to add filtration
     */
    public Map<String, String> findAllConfigs(List<String> keys) {
        return keys.stream()
                .map(it -> {
                    String value = environment.getProperty(it, String.class);
                    return Map.entry(it, value != null ? value : "");
                })
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }


    /**
     * Get a single config by key, or null if missing.
     */
    public String findConfigByKey(String key) {
        return environment.getProperty(key);
    }
}
