package org.example.gatewayservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import org.example.gatewayservice.service.ProxyGatewayFacade;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/proxy")
public class GatewayController {

    private final ProxyGatewayFacade gatewayFacade;

    public GatewayController(ProxyGatewayFacade gatewayFacade) {
        this.gatewayFacade = gatewayFacade;
    }

    @Operation(summary = "Proxy request to a named service")
    @RequestMapping("/{serviceName}/**")
    public ResponseEntity<byte[]> proxy(@PathVariable String serviceName, HttpServletRequest request) throws IOException {
        return gatewayFacade.handleProxyRequest(serviceName, request);
    }
}
