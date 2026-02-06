package com.example.FennixCommerceJavaAssignment.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.UUID;

@Component
public class LoggingInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(LoggingInterceptor.class);

    @Autowired(required = false)
    private PerformanceMetrics performanceMetrics;
    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_ID_MDC = "correlationId";
    private static final String REQUEST_METHOD_MDC = "requestMethod";
    private static final String REQUEST_URI_MDC = "requestURI";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        long startTime = System.currentTimeMillis();
        request.setAttribute("startTime", startTime);

        String correlationId = request.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }

        response.setHeader(CORRELATION_ID_HEADER, correlationId);

        MDC.put(CORRELATION_ID_MDC, correlationId);
        MDC.put(REQUEST_METHOD_MDC, request.getMethod());
        MDC.put(REQUEST_URI_MDC, request.getRequestURI());

        logger.info("Incoming request: {} {} from {}", 
            request.getMethod(), 
            request.getRequestURI(),
            request.getRemoteAddr());

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) {
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        long startTime = (Long) request.getAttribute("startTime");
        long duration = System.currentTimeMillis() - startTime;

        String logMessage = String.format(
            "Outgoing response: %s %s - Status: %d - Duration: %dms",
            request.getMethod(),
            request.getRequestURI(),
            response.getStatus(),
            duration
        );

        if (ex != null) {
            logger.error("{} - Exception: {}", logMessage, ex.getMessage(), ex);
        } else if (response.getStatus() >= 400) {
            logger.warn(logMessage);
        } else {
            logger.info(logMessage);
        }

        if (duration > 1000) {
            logger.warn("Slow request detected: {} {} took {}ms", 
                request.getMethod(), 
                request.getRequestURI(), 
                duration);
        }

        if (performanceMetrics != null) {
            performanceMetrics.recordRequest(request.getRequestURI(), request.getMethod(), duration);
        }

        MDC.clear();
    }
}

