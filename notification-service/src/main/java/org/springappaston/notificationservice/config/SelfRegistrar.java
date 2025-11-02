package org.springappaston.notificationservice.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@Profile("discovery-server")
public class SelfRegistrar {

    private static final Logger LOG = LoggerFactory.getLogger(SelfRegistrar.class);
    private final RestTemplate rest = new RestTemplate();

    @Value("${spring.application.name:gateway-service}")
    private String serviceName;

    @Value("${server.port}")
    private int port;

    @Value("${discovery.service.url}")
    private String discoveryUrl;

    @Value("${server.address:localhost}")
    private String host;

    @PostConstruct
    public void register() {
        try {
            var instance = new ServiceInstanceDto(serviceName, host, port);
            var headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            rest.postForEntity(discoveryUrl, new HttpEntity<>(instance, headers), Void.class);
            LOG.info("Registered {} at {}", instance, discoveryUrl);
        } catch (Exception e) {
            LOG.error("Failed to register self: {}", e.getMessage(), e);
        }
    }

    record ServiceInstanceDto(String serviceName, String host, Integer port) {
    }
}
