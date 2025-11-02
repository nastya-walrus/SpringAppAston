package org.example.discoveryservice.service;

import org.example.discoveryservice.dto.ServiceInstanceDto;
import org.example.discoveryservice.repository.InMemoryRegistryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
@EnableScheduling
public class RegistryCleanupTask {

    private static final Logger LOG = LoggerFactory.getLogger(RegistryCleanupTask.class);

    private final InMemoryRegistryRepository repository;
    private final RestTemplate rest = new RestTemplate();
    private final long deregisterAfterSec;

    public RegistryCleanupTask(
            InMemoryRegistryRepository repository,
            @Value("${discovery.deregister.after.seconds:90}") long deregisterAfterSec) {
        this.repository = repository;
        this.deregisterAfterSec = deregisterAfterSec;
    }

    @Scheduled(fixedRateString = "${discovery.cleanup.interval.seconds:30000}")
    public void cleanup() {
        LOG.debug("Running registry cleanup...");
        Instant now = Instant.now();

        repository.listAll()
                .values()
                .stream()
                .flatMap(List::stream)
                .forEach(instance -> {
                    boolean healthy = checkHealth(instance);

                    if (healthy) {
                        instance.updateHeartbeat();
                        LOG.debug("{} is healthy", instance);
                    } else if (Duration.between(instance.getLastHeartbeat(), now).getSeconds() > deregisterAfterSec) {
                        repository.deregister(instance);
                        LOG.warn("Deregistered {} due to repeated healthcheck failures", instance);
                    } else {
                        LOG.warn("{} failed health check, will retry later", instance);
                    }
                });
    }

    private boolean checkHealth(ServiceInstanceDto instance) {
        LOG.debug("Checking health for service {}", instance);
        String url = instance.healthUrl();
        try {
            ResponseEntity<String> response = rest.getForEntity(url, String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (RestClientException e) {
            LOG.debug("Health check failed for {}: {}", instance, e.getMessage());
            return false;
        }
    }
}