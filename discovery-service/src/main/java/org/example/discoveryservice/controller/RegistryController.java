package org.example.discoveryservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.discoveryservice.dto.ServiceInstanceDto;
import org.example.discoveryservice.service.RegistryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/registry")
@Tag(name = "Registry")
public class RegistryController {

    private static final Logger LOG = LoggerFactory.getLogger(RegistryController.class);
    private final RegistryService service;

    public RegistryController(RegistryService service) {
        this.service = service;
    }

    @Operation(summary = "Register an instance")
    @PostMapping
    public ResponseEntity<Void> register(@RequestBody @Valid ServiceInstanceDto instance) {
        LOG.info("Register {}", instance);
        service.register(instance);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Deregister an instance")
    @DeleteMapping
    public ResponseEntity<Void> deregister(@RequestBody @Valid ServiceInstanceDto instance) {
        LOG.info("Deregister {}", instance);
        service.deregister(instance);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "List instances for a service")
    @GetMapping("/{serviceName}")
    public ResponseEntity<?> list(@PathVariable String serviceName) {
        LOG.info("List {}", serviceName);
        return ResponseEntity.ok(service.list(serviceName));
    }

    @Operation(summary = "List all services")
    @GetMapping
    public ResponseEntity<Map<String, java.util.List<ServiceInstanceDto>>> all() {
        LOG.info("List all");
        return ResponseEntity.ok(service.listAll());
    }

    @Operation(summary = "Resolve one instance for a service")
    @GetMapping("/{serviceName}/resolve")
    public ResponseEntity<ServiceInstanceDto> resolve(@PathVariable String serviceName) {
        LOG.info("Resolve {}", serviceName);
        return service.resolve(serviceName).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
