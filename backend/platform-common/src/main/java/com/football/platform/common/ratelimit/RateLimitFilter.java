package com.football.platform.common.ratelimit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.common.exception.CommonErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 阶段 J-007 限流拦截器。
 * 默认对后台高敏感接口（登录、报告生成、采集任务手动执行、CSV 导出）启用按 IP 限流。
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(RateLimitFilter.class);
    private static final AntPathMatcher MATCHER = new AntPathMatcher();

    private final RateLimitProperties properties;
    private final RateLimiter rateLimiter;
    private final ObjectMapper objectMapper;

    public RateLimitFilter(RateLimitProperties properties, RateLimiter rateLimiter, ObjectMapper objectMapper) {
        this.properties = properties;
        this.rateLimiter = rateLimiter;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!properties.isEnabled()) {
            chain.doFilter(request, response);
            return;
        }
        Map<String, Integer> rules = properties.asMap();
        if (rules.isEmpty()) {
            chain.doFilter(request, response);
            return;
        }
        String path = request.getRequestURI();
        String method = request.getMethod().toUpperCase();
        Integer limit = null;
        String matchedPattern = null;
        for (Map.Entry<String, Integer> entry : rules.entrySet()) {
            String[] parts = entry.getKey().split(" ", 2);
            if (parts.length != 2) {
                continue;
            }
            if (!parts[0].equalsIgnoreCase(method)) {
                continue;
            }
            if (MATCHER.match(parts[1], path)) {
                limit = entry.getValue();
                matchedPattern = parts[1];
                break;
            }
        }
        if (limit == null) {
            chain.doFilter(request, response);
            return;
        }
        String ip = clientIp(request);
        String key = method + ":" + matchedPattern + ":" + ip;
        if (rateLimiter.allow(key, limit)) {
            chain.doFilter(request, response);
            return;
        }
        LOGGER.warn("限流触发 {} {} from {}", method, path, ip);
        response.setStatus(429);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), ApiResponse.fail(CommonErrorCode.TOO_MANY_REQUESTS, "请求过于频繁，请稍后再试"));
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            int commaIndex = forwarded.indexOf(',');
            return commaIndex > 0 ? forwarded.substring(0, commaIndex).trim() : forwarded.trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(realIp)) {
            return realIp;
        }
        return request.getRemoteAddr();
    }
}