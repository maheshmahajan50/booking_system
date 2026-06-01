package com.booking.filters;

import com.booking.service.RateLimitService;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String key = resolveClientKey(request);

        Bucket bucket = rateLimitService.resolveBucket(key);

        if (!bucket.tryConsume(1)) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.getWriter().write("""
                {
                  "error":"Too Many Requests",
                  "message":"Rate limit exceeded"
                }
                """);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String resolveClientKey(HttpServletRequest request) {

        String parentId = request.getHeader("X-Parent-Id");
        if (parentId != null) {
            return "PARENT_" + parentId;
        }

        String teacherId = request.getHeader("X-Teacher-Id");
        if (teacherId != null) {
            return "TEACHER_" + teacherId;
        }

        return request.getRemoteAddr();
    }
}