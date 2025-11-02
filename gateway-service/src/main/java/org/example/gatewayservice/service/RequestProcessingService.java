package org.example.gatewayservice.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.util.Collections;

@Service
public class RequestProcessingService {

    public String extractPath(HttpServletRequest request, String serviceName) {
        String prefix = "/proxy/" + serviceName;
        String full = request.getRequestURI();
        return full.substring(prefix.length());
    }

    public HttpMethod extractMethod(HttpServletRequest request) {
        return HttpMethod.valueOf(request.getMethod());
    }

    public HttpHeaders buildHeaders(HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        var names = request.getHeaderNames();
        if (names == null) return headers;

        while (names.hasMoreElements()) {
            String name = names.nextElement();
            // Используем Collections.list для безопасного преобразования Enumeration
            headers.put(name, Collections.list(request.getHeaders(name)));
        }
        return headers;
    }

    public byte[] extractBody(HttpServletRequest request) throws IOException {
        return StreamUtils.copyToByteArray(request.getInputStream());
    }
}