package com.football.platform.ai.application.router;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.ai.domain.AiCallLog;
import com.football.platform.ai.infrastructure.mapper.AiCallLogMapper;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.system.domain.AiProvider;
import com.football.platform.system.infrastructure.mapper.AiProviderMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class AiProviderRouter {

    private static final int FAILURE_WINDOW_MINUTES = 5;
    private static final int FAILURE_THRESHOLD = 3;

    private final AiProviderMapper aiProviderMapper;
    private final AiCallLogMapper aiCallLogMapper;

    public AiProviderRouter(AiProviderMapper aiProviderMapper, AiCallLogMapper aiCallLogMapper) {
        this.aiProviderMapper = aiProviderMapper;
        this.aiCallLogMapper = aiCallLogMapper;
    }

    public List<AiProvider> listEnabled() {
        return aiProviderMapper.selectList(new LambdaQueryWrapper<AiProvider>()
                .eq(AiProvider::getStatus, 1)
                .orderByAsc(AiProvider::getPriority)
                .orderByAsc(AiProvider::getId));
    }

    public AiProvider selectPrimary() {
        return selectPrimary(null);
    }

    public AiProvider selectPrimary(Long preferredProviderId) {
        if (preferredProviderId != null) {
            AiProvider preferred = aiProviderMapper.selectById(preferredProviderId);
            if (preferred != null && Integer.valueOf(1).equals(preferred.getStatus())) {
                return preferred;
            }
        }
        List<AiProvider> providers = listEnabled();
        if (providers.isEmpty()) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "未找到可用的 AI 服务商");
        }
        Map<Long, Integer> failureCount = recentFailureCount();
        List<AiProvider> ranked = new ArrayList<>(providers);
        ranked.sort(Comparator
                .<AiProvider>comparingInt(provider -> failureCount.getOrDefault(provider.getId(), 0))
                .thenComparingInt(AiProvider::getPriority)
                .thenComparingLong(AiProvider::getId));
        return ranked.get(0);
    }

    public AiProvider selectFallback(AiProvider current) {
        List<AiProvider> providers = listEnabled();
        if (providers.size() < 2) {
            return null;
        }
        Map<Long, Integer> failureCount = recentFailureCount();
        List<AiProvider> ranked = new ArrayList<>(providers);
        ranked.removeIf(p -> current != null && p.getId().equals(current.getId()));
        if (ranked.isEmpty()) {
            return null;
        }
        ranked.sort(Comparator
                .<AiProvider>comparingInt(provider -> failureCount.getOrDefault(provider.getId(), 0))
                .thenComparingInt(AiProvider::getPriority)
                .thenComparingLong(AiProvider::getId));
        return ranked.get(0);
    }

    public Map<Long, Integer> recentFailureCount() {
        LocalDateTime start = LocalDateTime.now().minusMinutes(FAILURE_WINDOW_MINUTES);
        List<AiCallLog> logs = aiCallLogMapper.selectList(new LambdaQueryWrapper<AiCallLog>()
                .ge(AiCallLog::getCreatedAt, start)
                .eq(AiCallLog::getSuccess, 0));
        Map<Long, Integer> counter = new HashMap<>();
        for (AiCallLog log : logs) {
            if (log.getProviderId() == null) {
                continue;
            }
            counter.merge(log.getProviderId(), 1, Integer::sum);
        }
        return counter;
    }

    public boolean isOverFailureThreshold(Long providerId) {
        return recentFailureCount().getOrDefault(providerId, 0) >= FAILURE_THRESHOLD;
    }
}
