package org.example.discoveryservice.repository;

import org.example.discoveryservice.dto.ServiceInstanceDto;
import org.hibernate.validator.internal.util.logging.Log;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryRegistryRepository {

    private final Map<String, Set<ServiceInstanceDto>> registry = new ConcurrentHashMap<>();

    public void register(ServiceInstanceDto instance) {
        registry.computeIfAbsent(instance.getServiceName(), k -> ConcurrentHashMap.newKeySet()).add(instance);
    }

    public void deregister(ServiceInstanceDto instance) {
        Set<ServiceInstanceDto> set = registry.get(instance.getServiceName());
        if (set != null) {
            set.remove(instance);
            if (set.isEmpty()) registry.remove(instance.getServiceName());
        }
    }

    public List<ServiceInstanceDto> list(String serviceName) {
        var set = registry.get(serviceName);
        if (set == null) return List.of();
        return new ArrayList<>(set);
    }

    public Map<String, List<ServiceInstanceDto>> listAll() {
        var result = new HashMap<String, List<ServiceInstanceDto>>();
        registry.forEach((k, v) -> result.put(k, new ArrayList<>(v)));
        return result;
    }

    public Optional<ServiceInstanceDto> resolve(String serviceName) {
        var list = list(serviceName);
        if (list.isEmpty()) return Optional.empty();
        return Optional.of(list.get(new Random().nextInt(list.size())));
    }
}
