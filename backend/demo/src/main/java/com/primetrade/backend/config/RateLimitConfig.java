package com.primetrade.backend.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate limiting configuration using Bucket4j.
 * Limits API requests per IP address to prevent abuse.
 */
@Configuration
public class RateLimitConfig {

    @Value("${app.rate-limit.requests-per-minute:100}")
    private int requestsPerMinute;

    /**
     * Creates a rate limiting bucket for an IP address.
     * Uses token bucket algorithm with refill.
     */
    @Bean
    public RateLimitService rateLimitService() {
        return new RateLimitService(requestsPerMinute);
    }

    /**
     * Service to manage rate limiting buckets per IP.
     */
    public static class RateLimitService {
        private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
        private final int requestsPerMinute;

        public RateLimitService(int requestsPerMinute) {
            this.requestsPerMinute = requestsPerMinute;
        }

        public Bucket resolveBucket(String ip) {
            return buckets.computeIfAbsent(ip, this::createNewBucket);
        }

        private Bucket createNewBucket(String ip) {
            Bandwidth limit = Bandwidth.classic(
                requestsPerMinute,
                Refill.intervally(requestsPerMinute, Duration.ofMinutes(1))
            );
            return Bucket.builder()
                .addLimit(limit)
                .build();
        }

        public boolean tryConsume(String ip) {
            return resolveBucket(ip).tryConsume(1);
        }
    }

    /**
     * Rate limiting filter that intercepts requests.
     */
    @Component
    @Order(1)
    @ConditionalOnProperty(name = "app.rate-limit.enabled", havingValue = "true")
    public static class RateLimitFilter implements Filter {

        private final RateLimitService rateLimitService;

        public RateLimitFilter(RateLimitService rateLimitService) {
            this.rateLimitService = rateLimitService;
        }

        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
                throws IOException, ServletException {
            
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            HttpServletResponse httpResponse = (HttpServletResponse) response;

            String clientIp = getClientIP(httpRequest);

            if (!rateLimitService.tryConsume(clientIp)) {
                httpResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                httpResponse.setContentType("application/json");
                httpResponse.getWriter().write(
                    "{\"success\":false,\"message\":\"Too many requests. Please try again later.\",\"data\":null}"
                );
                return;
            }

            chain.doFilter(request, response);
        }

        private String getClientIP(HttpServletRequest request) {
            String xForwardedFor = request.getHeader("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                return xForwardedFor.split(",")[0].trim();
            }
            String xRealIp = request.getHeader("X-Real-IP");
            if (xRealIp != null && !xRealIp.isEmpty()) {
                return xRealIp;
            }
            return request.getRemoteAddr();
        }
    }
}
