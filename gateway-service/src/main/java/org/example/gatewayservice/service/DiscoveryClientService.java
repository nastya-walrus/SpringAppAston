package org.example.gatewayservice.service;

import org.example.gatewayservice.dto.ServiceInstanceDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

@Service
public class DiscoveryClientService {

    private static final Logger LOG = LoggerFactory.getLogger(DiscoveryClientService.class);
    private final RestTemplate rest = new RestTemplate();

    @Value("${discovery.service.url}")
    private String registryUrl;

    public Optional<ServiceInstanceDto> resolve(String serviceName) {
        LOG.debug("Resolving service: {}", serviceName);
        try {
            String uri = registryUrl + "/" + serviceName + "/resolve";
            LOG.info("Resolving {} via {}", serviceName, uri);
            ResponseEntity<ServiceInstanceDto> resp = rest.getForEntity(uri, ServiceInstanceDto.class);
            if (resp.getStatusCode().is2xxSuccessful()) return Optional.ofNullable(resp.getBody());
            return Optional.empty();
        } catch (Exception e) {
            LOG.error("Resolve failed: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

    public List<ServiceInstanceDto> list(String serviceName) {
        LOG.debug("Listing service: {}", serviceName);
        String uri = registryUrl + "/" + serviceName;
        return rest.exchange(uri, HttpMethod.GET, null, new ParameterizedTypeReference<List<ServiceInstanceDto>>() {
        }).getBody();
    }
}
