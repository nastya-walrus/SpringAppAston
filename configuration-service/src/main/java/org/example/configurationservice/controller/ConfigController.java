package org.example.configurationservice.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.example.configurationservice.dto.ConfigDto;
import org.example.configurationservice.dto.PortDto;
import org.example.configurationservice.service.ConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("configs")
@Tag(name = "Configurations", description = "Endpoints to fetch configuration from environment variables")
@Validated
public class ConfigController {

    private static final Logger logger = LoggerFactory.getLogger(ConfigController.class);

    private final ConfigService service;

    public ConfigController(ConfigService service) {
        this.service = service;
    }

    @Operation(summary = "Get configs by keys (comma separated)")
    @ApiResponse(description = "Environment configs for given keys", responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ConfigDto.class)))
    @GetMapping
    public ResponseEntity<ConfigDto> getConfigs(@RequestParam(name = "keys") @NotBlank String keysParam) {
        logger.info("GET /api/v1/configs?keys={} - getConfigs", keysParam);
        List<String> keys = Arrays.stream(keysParam.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        return ResponseEntity.ok(service.getConfigs(keys));
    }

    @Operation(summary = "Get config by key")
    @ApiResponse(description = "The config value", responseCode = "200",
            content = @Content(mediaType = MediaType.TEXT_PLAIN_VALUE))
    @ApiResponse(description = "Not found", responseCode = "404", content = @Content)
    @GetMapping("/{key}")
    public ResponseEntity<String> getByKey(@PathVariable @NotBlank String key) {
        logger.info("GET /api/v1/configs/{} - getByKey", key);
        String val = service.getConfig(key);
        if (val == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(val);
    }

    @Operation(summary = "Get an available port")
    @ApiResponse(description = "An available ephemeral port for a new web server", responseCode = "200",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = PortDto.class)))
    @GetMapping("/available-port")
    public ResponseEntity<PortDto> getAvailablePort() {
        logger.info("GET /api/v1/configs/available-port - getAvailablePort");
        int port = service.findAvailablePort();
        return ResponseEntity.ok(new PortDto(port));
    }
}
