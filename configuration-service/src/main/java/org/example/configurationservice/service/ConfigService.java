package org.example.configurationservice.service;

import org.example.configurationservice.dto.ConfigDto;
import org.example.configurationservice.repository.EnvConfigRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.List;
import java.util.Map;


@Service
public class ConfigService {


    private final EnvConfigRepository repository;


    public ConfigService(EnvConfigRepository repository) {
        this.repository = repository;
    }


    public ConfigDto getConfigs(List<String> keys) {
        Map<String, String> all = repository.findAllConfigs(keys);
        return new ConfigDto(all);
    }


    public String getConfig(String key) {
        return repository.findConfigByKey(key);
    }


    public int findAvailablePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            socket.setReuseAddress(true);
            return socket.getLocalPort();
        } catch (IOException e) {
            throw new RuntimeException("Unable to find available port", e);
        }
    }
}