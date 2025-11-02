package org.example.gatewayservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Random;

@Service
public class CircuitBreakerTtlService {

    private static final Logger LOG = LoggerFactory.getLogger(CircuitBreakerTtlService.class);
    private final Random random = new Random();

    private final long maxRequestAgeMs;
    private final int maxSimulatedDelayMs;

    public CircuitBreakerTtlService(
            @Value("${gateway.circuitbreaker.ttl.max-age-ms:5000}") long maxRequestAgeMs,
            @Value("${gateway.circuitbreaker.ttl.max-simulated-delay-ms:1500}") int maxSimulatedDelayMs
    ) {
        this.maxRequestAgeMs = maxRequestAgeMs;
        this.maxSimulatedDelayMs = maxSimulatedDelayMs;
    }

    /**
     * Имитирует случайную сетевую задержку для тестирования логики TTL.
     */
    public void simulateRandomDelay() {
        if (maxSimulatedDelayMs <= 0) return;

        long delay = random.nextInt(maxSimulatedDelayMs);
        try {
            Thread.sleep(delay);
            LOG.info("Simulated delay of {}ms (Max: {}ms).", delay, maxSimulatedDelayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Проверяет, не превышен ли TTL запроса.
     * @param request текущий HTTP-запрос.
     * @return true, если запрос просрочен.
     */
    public boolean isRequestTooOld(HttpServletRequest request) {
        String timestampHeader = request.getHeader("X-Request-Timestamp");
        if (timestampHeader == null) {
            return false; // Нет заголовка, считаем актуальным
        }

        try {
            long requestTime = Long.parseLong(timestampHeader);
            long currentTime = System.currentTimeMillis();
            long age = currentTime - requestTime;

            boolean isTooOld = age > maxRequestAgeMs;
            if (isTooOld) {
                LOG.warn("Request age {}ms > Max TTL {}ms. Rejecting.", age, maxRequestAgeMs);
            }
            return isTooOld;
        } catch (NumberFormatException e) {
            LOG.warn("Invalid X-Request-Timestamp format: {}", timestampHeader);
            return false;
        }
    }
}