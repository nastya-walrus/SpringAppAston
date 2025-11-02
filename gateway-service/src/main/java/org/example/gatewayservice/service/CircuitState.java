package org.example.gatewayservice.service;

public enum CircuitState {
    CLOSED,      // Все запросы разрешены. Отслеживаем ошибки.
    OPEN,        // Все запросы блокируются и сразу возвращают ошибку. Ждем тайм-аута.
    HALF_OPEN    // Разрешено ограниченное число запросов для проверки здоровья сервиса.
}
