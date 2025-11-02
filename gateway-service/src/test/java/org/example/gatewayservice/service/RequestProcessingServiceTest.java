package org.example.gatewayservice.service;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RequestProcessingServiceTest {

    private RequestProcessingService service;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        service = new RequestProcessingService();
        request = mock(HttpServletRequest.class);
    }

    // ----------------------------------------------------
    // extractPath()
    // ----------------------------------------------------
    @Test
    void testExtractPath_removesProxyPrefix() {
        when(request.getRequestURI()).thenReturn("/proxy/user-service/api/v1/users");
        String result = service.extractPath(request, "user-service");
        assertEquals("/api/v1/users", result);
    }

    @Test
    void testExtractPath_emptyAfterPrefix() {
        when(request.getRequestURI()).thenReturn("/proxy/test-service");
        String result = service.extractPath(request, "test-service");
        assertEquals("", result);
    }

    // ----------------------------------------------------
    // extractMethod()
    // ----------------------------------------------------
    @Test
    void testExtractMethod_returnsCorrectHttpMethod() {
        when(request.getMethod()).thenReturn("POST");
        HttpMethod result = service.extractMethod(request);
        assertEquals(HttpMethod.POST, result);
    }

    // ----------------------------------------------------
    // buildHeaders()
    // ----------------------------------------------------
    @Test
    void testBuildHeaders_returnsEmptyWhenNoHeaderNames() {
        when(request.getHeaderNames()).thenReturn(null);
        HttpHeaders headers = service.buildHeaders(request);
        assertTrue(headers.isEmpty());
    }

    @Test
    void testBuildHeaders_buildsHeaderMap() {
        Enumeration<String> names = Collections.enumeration(Collections.singleton("Authorization"));
        when(request.getHeaderNames()).thenReturn(names);
        when(request.getHeaders("Authorization")).thenReturn(Collections.enumeration(Collections.singleton("Bearer 123")));

        HttpHeaders headers = service.buildHeaders(request);
        assertEquals(1, headers.size());
        assertEquals("Bearer 123", headers.getFirst("Authorization"));
    }

    @Test
    void testBuildHeaders_multipleHeaders() {
        Vector<String> headerNames = new Vector<>();
        headerNames.add("X-Test");
        headerNames.add("X-Another");
        when(request.getHeaderNames()).thenReturn(headerNames.elements());
        when(request.getHeaders("X-Test")).thenReturn(Collections.enumeration(Collections.singleton("A")));
        when(request.getHeaders("X-Another")).thenReturn(Collections.enumeration(Collections.singleton("B")));

        HttpHeaders headers = service.buildHeaders(request);
        assertEquals(2, headers.size());
        assertEquals("A", headers.getFirst("X-Test"));
        assertEquals("B", headers.getFirst("X-Another"));
    }

    // ----------------------------------------------------
    // extractBody()
    // ----------------------------------------------------
    @Test
    void testExtractBody_readsBodySuccessfully() throws IOException {
        byte[] body = "Hello".getBytes();
        ServletInputStream inputStream = new DelegatingServletInputStream(body);
        when(request.getInputStream()).thenReturn(inputStream);

        byte[] result = service.extractBody(request);
        assertArrayEquals(body, result);
    }

    @Test
    void testExtractBody_throwsIOException() throws IOException {
        when(request.getInputStream()).thenThrow(new IOException("stream error"));
        assertThrows(IOException.class, () -> service.extractBody(request));
    }

    // helper class to simulate ServletInputStream
    private static class DelegatingServletInputStream extends ServletInputStream {
        private final ByteArrayInputStream delegate;

        DelegatingServletInputStream(byte[] bytes) {
            this.delegate = new ByteArrayInputStream(bytes);
        }

        @Override
        public int read() {
            return delegate.read();
        }

        @Override
        public boolean isFinished() {
            return delegate.available() == 0;
        }

        @Override
        public boolean isReady() {
            return true;
        }

        @Override
        public void setReadListener(ReadListener readListener) {
            // no-op for test
        }
    }
}
