package org.example.discoveryservice.service;

import org.example.discoveryservice.dto.ServiceInstanceDto;
import org.example.discoveryservice.repository.InMemoryRegistryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class RegistryService {

    public static final Logger LOG = LoggerFactory.getLogger(RegistryService.class);

    private final InMemoryRegistryRepository repo;

    public RegistryService(InMemoryRegistryRepository repo) {
        this.repo = repo;
    }

    public void register(ServiceInstanceDto instance) {
        LOG.debug("Registering service: {}", instance);
        repo.register(instance);
        LOG.info("Registered service: {}", instance);
        if(LOG.isDebugEnabled()) LOG.debug("Now we have services: {}",  listAll());
    }

    public void deregister(ServiceInstanceDto instance) {
        LOG.debug("Deregistering service: {}", instance);
        repo.deregister(instance);
        LOG.info("Deregistered service: {}", instance);
        if(LOG.isDebugEnabled()) LOG.debug("Now we have services: {}",  repo.listAll());
    }

    public List<ServiceInstanceDto> list(String name) {
        LOG.debug("Listing services with name: {}", name);
        List<ServiceInstanceDto> list = repo.list(name);
        LOG.info("Found {} services with name: {} ({})", list.size(), name, list);
        return list;
    }

    public Map<String, List<ServiceInstanceDto>> listAll() {
        LOG.debug("Requested to list all services");
        var all = repo.listAll();
        LOG.info("Found {} services: {}", all.size(), all);
        return all;
    }

    public Optional<ServiceInstanceDto> resolve(String name) {
        LOG.debug("Resolving service: {}", name);
        var resolve = repo.resolve(name);
        LOG.info("Resolved service: {} by name {}", resolve, name);
        return resolve;
    }
}
