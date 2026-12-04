package com.example.todo.common.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Instant requestedAt = Instant.now();
        long startedAt = System.nanoTime();
        boolean unhandled = false;
        try {
            chain.doFilter(request, response);
        } catch (IOException | ServletException | RuntimeException exception) {
            unhandled = true;
            Throwable cause = exception.getCause() == null ? exception : exception.getCause();
            StackTraceElement[] trace = cause.getStackTrace();
            String origin = trace.length == 0 ? "unknown" : trace[0].getClassName() + ":" + trace[0].getLineNumber();
            log.error("unhandled request error type={} origin={}", cause.getClass().getName(), origin);
            throw exception;
        } finally {
            long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
            int status = unhandled && response.getStatus() < 400
                    ? HttpServletResponse.SC_INTERNAL_SERVER_ERROR : response.getStatus();
            log.info("request at={} method={} path={} status={} durationMs={}",
                    requestedAt, request.getMethod(), request.getRequestURI(), status, elapsedMillis);
        }
    }
}
