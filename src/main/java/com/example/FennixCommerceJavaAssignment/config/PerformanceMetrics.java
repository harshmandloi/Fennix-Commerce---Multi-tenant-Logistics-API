package com.example.FennixCommerceJavaAssignment.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class PerformanceMetrics {

    private static final Logger logger = LoggerFactory.getLogger("PERFORMANCE");
    private static final Logger appLogger = LoggerFactory.getLogger(PerformanceMetrics.class);

    private final ConcurrentHashMap<String, AtomicLong> requestCounts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> totalDuration = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> maxDuration = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> minDuration = new ConcurrentHashMap<>();

    public void recordRequest(String endpoint, String method, long duration) {
        String key = method + " " + endpoint;
        
        requestCounts.putIfAbsent(key, new AtomicLong(0));
        totalDuration.putIfAbsent(key, new AtomicLong(0));
        maxDuration.putIfAbsent(key, new AtomicLong(0));
        minDuration.putIfAbsent(key, new AtomicLong(Long.MAX_VALUE));

        requestCounts.get(key).incrementAndGet();
        totalDuration.get(key).addAndGet(duration);
        
        long currentMax = maxDuration.get(key).get();
        while (duration > currentMax && !maxDuration.get(key).compareAndSet(currentMax, duration)) {
            currentMax = maxDuration.get(key).get();
        }
        
        long currentMin = minDuration.get(key).get();
        while (duration < currentMin && !minDuration.get(key).compareAndSet(currentMin, duration)) {
            currentMin = minDuration.get(key).get();
        }

        MDC.put("endpoint", endpoint);
        MDC.put("method", method);
        logger.info("{}ms", duration);
        MDC.remove("endpoint");
        MDC.remove("method");
    }

    public void logMetrics() {
        appLogger.info("=== Performance Metrics Summary ===");
        requestCounts.forEach((endpoint, count) -> {
            long total = totalDuration.get(endpoint).get();
            long avg = count.get() > 0 ? total / count.get() : 0;
            long max = maxDuration.get(endpoint).get();
            long min = minDuration.get(endpoint).get() == Long.MAX_VALUE ? 0 : minDuration.get(endpoint).get();
            
            appLogger.info("Endpoint: {} | Requests: {} | Avg: {}ms | Min: {}ms | Max: {}ms",
                endpoint, count.get(), avg, min, max);
        });
        appLogger.info("===================================");
    }

    public void resetMetrics() {
        requestCounts.clear();
        totalDuration.clear();
        maxDuration.clear();
        minDuration.clear();
        appLogger.info("Performance metrics reset");
    }
}

