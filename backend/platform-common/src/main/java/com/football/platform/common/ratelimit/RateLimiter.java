package com.football.platform.common.ratelimit;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Component;

/**
 * 基于内存滑动窗口的简易限流器。
 * 按 key（IP + 接口路径）记录窗口内的请求次数，超过阈值返回 false。
 * <p>
 * 阶段 J-007 MVP：内存实现，不依赖 Redis；后续如需多实例共享可平滑迁移到 Bucket4j-Redis。
 */
@Component
public class RateLimiter {

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final long windowMs;

    public RateLimiter(RateLimitProperties properties) {
        this.windowMs = properties.getWindowSeconds() * 1000L;
    }

    public boolean allow(String key, int limit) {
        long now = System.currentTimeMillis();
        Window window = windows.computeIfAbsent(key, k -> new Window(now));
        synchronized (window) {
            if (now - window.startAt >= windowMs) {
                window.startAt = now;
                window.count.set(0);
            }
            return window.count.incrementAndGet() <= limit;
        }
    }

    private static final class Window {
        long startAt;
        final AtomicLong count = new AtomicLong(0);

        Window(long startAt) {
            this.startAt = startAt;
        }
    }
}