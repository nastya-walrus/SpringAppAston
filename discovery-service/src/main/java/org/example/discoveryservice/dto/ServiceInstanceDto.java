package org.example.discoveryservice.dto;

import java.time.Instant;

public class ServiceInstanceDto {

    private final String serviceName;
    private final String host;
    private final int port;
    private Instant lastHeartbeat;

    public ServiceInstanceDto(String serviceName, String host, int port) {
        this.serviceName = serviceName;
        this.host = host;
        this.port = port;
        this.lastHeartbeat = Instant.now();
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public Instant getLastHeartbeat() {
        return lastHeartbeat;
    }

    public void updateHeartbeat() {
        this.lastHeartbeat = Instant.now();
    }

    public String healthUrl() {
        return "http://" + host + ":" + port + "/health";
    }

    @Override
    public String toString() {
        return serviceName + "@" + host + ":" + port;
    }
}