package org.example.gatewayservice.service;

import org.example.gatewayservice.dto.ServiceInstanceDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.URI;

@Service
public class ProxyService {

    private static final Logger LOG = LoggerFactory.getLogger(ProxyService.class);

    private final RestTemplate rest;
    private final String discoveryBase;

    public ProxyService(@Value("${discovery.service.url}") String discoveryBase) {
        this.discoveryBase = discoveryBase;
        this.rest = new RestTemplate();
        rest.setErrorHandler(new DefaultResponseErrorHandler() {
            @Override
            public boolean hasError(ClientHttpResponse response) throws IOException {
                // Мы НЕ хотим, чтобы RestTemplate бросал исключение для 4xx/5xx,
                // поэтому всегда возвращаем false, если хотим получить тело ответа
                return false;
            }
        });
    }

    public ResponseEntity<byte[]> forward(ServiceInstanceDto target, String path, HttpMethod method, HttpHeaders headers, byte[] body) {
        LOG.info("Forwarding request to " + discoveryBase + path);
        try {
            URI uri = new URI("http", null, target.host(), target.port(), path, null, null);
            HttpEntity<byte[]> entity = new HttpEntity<>(body, headers);
            LOG.info("Forwarding {} to {}", method, uri);
            return rest.exchange(uri, method, entity, byte[].class);
        } catch (Exception e) {
            LOG.error("Failed to forward: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(e.getMessage().getBytes());
        }
    }
}

