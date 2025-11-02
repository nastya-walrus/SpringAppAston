package org.example.gatewayservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ManualCircuitBreakerService {

    private static final Logger LOG = LoggerFactory.getLogger(ManualCircuitBreakerService.class);

    // --- Конфигурация из application.yml (или Config Server) ---
    @Value("${circuit.breaker.failure-rate-threshold:50}")
    private int failureRateThreshold;

    @Value("${circuit.breaker.sliding-window-size:10}")
    private int slidingWindowSize;

    @Value("${circuit.breaker.minimum-number-of-calls:5}")
    private int minimumNumberOfCalls;

    @Value("${circuit.breaker.wait-duration-in-open-state-ms:10000}")
    private long waitDurationInOpenStateMs;

    @Value("${circuit.breaker.permitted-calls-in-half-open:3}")
    private int permittedCallsInHalfOpen;
    // -----------------------------------------------------------

    private volatile CircuitState state = CircuitState.CLOSED;
    private volatile Instant openTime = Instant.EPOCH;

    // Метрики для скользящего окна
    private AtomicInteger totalCalls = new AtomicInteger(0);
    private AtomicInteger failureCalls = new AtomicInteger(0);
    private AtomicInteger halfOpenAttempts = new AtomicInteger(0);

    // --- Основная логика ---

    /**
     * Проверяет, должен ли вызов быть разрешен или немедленно отклонен.
     * @return true, если вызов разрешен, false, если Circuit Breaker открыт.
     */
    public boolean isCallPermitted() {
        if (state == CircuitState.CLOSED) {
            return true;
        }

        if (state == CircuitState.OPEN) {
            // Проверяем, прошло ли время ожидания для перехода в HALF_OPEN
            if (Instant.now().isAfter(openTime.plusMillis(waitDurationInOpenStateMs))) {
                transitionToHalfOpen();
                return true; // Разрешаем первый вызов в HALF_OPEN
            }
            return false; // Заблокировано
        }

        // CircuitState.HALF_OPEN
        // Проверяем, не исчерпали ли мы разрешенное количество тестовых вызовов
        return halfOpenAttempts.get() < permittedCallsInHalfOpen;
    }

    /**
     * Регистрирует результат вызова.
     */
    public synchronized void recordOutcome(boolean success) {
        if (state == CircuitState.OPEN) {
            return; // Не отслеживаем результаты в состоянии OPEN
        }

        totalCalls.incrementAndGet();
        if (!success) {
            failureCalls.incrementAndGet();
        }

        // Логика перехода из HALF_OPEN
        if (state == CircuitState.HALF_OPEN) {
            halfOpenAttempts.incrementAndGet();
            if (success) {
                // Успех в HALF_OPEN -> переходим в CLOSED
                transitionToClosed();
            } else if (halfOpenAttempts.get() >= permittedCallsInHalfOpen) {
                // Исчерпаны попытки в HALF_OPEN, но все еще есть ошибки -> переходим обратно в OPEN
                transitionToOpen();
            }
            return;
        }

        // Логика мониторинга в CLOSED
        if (totalCalls.get() >= slidingWindowSize) {
            // Рассчитываем порог
            double failureRate = (double) failureCalls.get() / totalCalls.get() * 100;

            if (totalCalls.get() >= minimumNumberOfCalls && failureRate >= failureRateThreshold) {
                transitionToOpen();
            } else {
                // Сбрасываем окно, если не было перехода
                resetMetrics();
            }
        }
    }

    // --- Вспомогательные методы изменения состояния ---

    private void transitionToClosed() {
        state = CircuitState.CLOSED;
        resetMetrics();
        LOG.info("Circuit Breaker is now CLOSED. Service is healthy.");
    }

    private void transitionToOpen() {
        state = CircuitState.OPEN;
        openTime = Instant.now();
        resetMetrics();
        LOG.warn("Circuit Breaker is now OPEN. Failure rate exceeded threshold ({}%).", failureRateThreshold);
    }

    private void transitionToHalfOpen() {
        state = CircuitState.HALF_OPEN;
        halfOpenAttempts.set(0);
        LOG.info("Circuit Breaker is now HALF_OPEN. Permitting up to {} test calls.", permittedCallsInHalfOpen);
    }

    private void resetMetrics() {
        totalCalls.set(0);
        failureCalls.set(0);
        halfOpenAttempts.set(0);
    }

    /**
     * Полезно для логирования или Actuator.
     */
    public CircuitState getState() {
        return state;
    }
}

