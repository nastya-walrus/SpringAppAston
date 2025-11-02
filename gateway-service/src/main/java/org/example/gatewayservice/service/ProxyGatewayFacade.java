package org.example.gatewayservice.service;

import jakarta.servlet.http.HttpServletRequest;
import org.example.gatewayservice.dto.ServiceInstanceDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Optional;

@Service
public class ProxyGatewayFacade {

    private static final Logger LOG = LoggerFactory.getLogger(ProxyGatewayFacade.class);
    private final DiscoveryClientService discoveryService;
    private final ProxyService proxyService;
    private final CircuitBreakerTtlService ttlBreaker;
    private final ManualCircuitBreakerService manualBreaker;
    private final RequestProcessingService processingService;

    public ProxyGatewayFacade(DiscoveryClientService discoveryService, ProxyService proxyService,
                              CircuitBreakerTtlService ttlBreaker, ManualCircuitBreakerService manualBreaker,
                              RequestProcessingService processingService) {
        this.discoveryService = discoveryService;
        this.proxyService = proxyService;
        this.ttlBreaker = ttlBreaker;
        this.manualBreaker = manualBreaker;
        this.processingService = processingService;
    }

    public ResponseEntity<byte[]> handleProxyRequest(String serviceName, HttpServletRequest request) throws IOException {

        // 1. Проверка TTL (Circuit Breaker)
        if (ttlBreaker.isRequestTooOld(request)) {
            return ErrorResponseUtil.createErrorResponse(
                    HttpStatus.REQUEST_TIMEOUT, "Request Timeout", "Request TTL exceeded.", request.getRequestURI());
        }

        // 2. Проверка Manual Circuit Breaker
        if (!manualBreaker.isCallPermitted()) {
            return ErrorResponseUtil.createErrorResponse(
                    HttpStatus.SERVICE_UNAVAILABLE, "Circuit Open", "Manual Circuit Breaker is open.", request.getRequestURI());
        }

        // 3. Поиск целевого сервиса
        Optional<ServiceInstanceDto> target = discoveryService.resolve(serviceName);
        if (target.isEmpty()) {
            LOG.warn("Service instance not found for: {}", serviceName);
            return ErrorResponseUtil.createErrorResponse(
                    HttpStatus.SERVICE_UNAVAILABLE, "Service Unavailable",
                    String.format("Service '%s' is not registered.", serviceName), request.getRequestURI());
        }

        // 4. Обработка запроса
        String path = processingService.extractPath(request, serviceName);
        var method = processingService.extractMethod(request);
        var headers = processingService.buildHeaders(request);
        byte[] body = processingService.extractBody(request);

        // 5. Проксирование и регистрация результата
        ResponseEntity<byte[]> response = proxyService.forward(target.get(), path, method, headers, body);

        boolean isSuccess = response.getStatusCode().is2xxSuccessful();
        manualBreaker.recordOutcome(isSuccess);

        return response;
    }
}
