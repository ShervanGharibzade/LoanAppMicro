
package org.fl.authservice.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Component
@ConditionalOnBean(StringRedisTemplate.class)
@RequiredArgsConstructor
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    private final StringRedisTemplate redis;
    private final RateLimitProperties properties;
    private static final int TOO_MANY_REQUESTS = 429;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getRequestURI();

        String bucket = null;
        int max = 0;
        Duration ttl = Duration.ZERO;

        // Login Rate Limit
        if ("POST".equalsIgnoreCase(request.getMethod())
                && path.endsWith("/api/v1/auth/login")) {

            bucket = "login";
            max = properties.loginLimit();
            ttl = Duration.ofMinutes(15);

        }

        // Register Rate Limit
        else if ("POST".equalsIgnoreCase(request.getMethod())
                && path.endsWith("/api/v1/auth/register")) {

            bucket = "register";
            max = properties.registerLimit();
            ttl = Duration.ofHours(1);

        }

        // Check Rate Limit
        if (bucket != null
                && !allow(bucket, request.getRemoteAddr(), max, ttl)) {

            response.setStatus(TOO_MANY_REQUESTS);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());

            response.getWriter().write(
                    "{\"message\":\"Too many requests\"}"
            );

            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean allow(
            String bucket,
            String ip,
            int max,
            Duration ttl
    ) {

        try {

            String key = "rate-limit:" + bucket + ":" + ip;

            Long count = redis.opsForValue().increment(key);

            if (count == null) {
                return false;
            }

            if (count == 1L) {
                redis.expire(key, ttl);
            }

            return count <= max;

        } catch (Exception ex) {

            log.warn(
                    "Rate limit skipped because Redis is unavailable: {}",
                    ex.getMessage()
            );

            return true;
        }
    }
}
