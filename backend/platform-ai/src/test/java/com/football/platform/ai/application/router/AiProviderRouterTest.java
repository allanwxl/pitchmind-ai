package com.football.platform.ai.application.router;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.ai.domain.AiCallLog;
import com.football.platform.ai.infrastructure.mapper.AiCallLogMapper;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.system.domain.AiProvider;
import com.football.platform.system.infrastructure.mapper.AiProviderMapper;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class AiProviderRouterTest {

    @Test
    void throwsWhenNoEnabledProviders() {
        AiProviderMapper providerMapper = Mockito.mock(AiProviderMapper.class);
        AiCallLogMapper callLogMapper = Mockito.mock(AiCallLogMapper.class);
        Mockito.when(providerMapper.selectList(Mockito.any(LambdaQueryWrapper.class))).thenReturn(List.of());
        AiProviderRouter router = new AiProviderRouter(providerMapper, callLogMapper);
        assertThrows(BusinessException.class, router::selectPrimary);
    }

    @Test
    void returnsTopPriorityProvider() {
        AiProviderMapper providerMapper = Mockito.mock(AiProviderMapper.class);
        AiCallLogMapper callLogMapper = Mockito.mock(AiCallLogMapper.class);
        AiProvider p1 = newProvider(1L, 10, 1);
        AiProvider p2 = newProvider(2L, 20, 1);
        Mockito.when(providerMapper.selectList(Mockito.any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(p1, p2));
        Mockito.when(callLogMapper.selectList(Mockito.any(LambdaQueryWrapper.class))).thenReturn(List.of());
        AiProviderRouter router = new AiProviderRouter(providerMapper, callLogMapper);
        assertEquals(1L, router.selectPrimary().getId());
    }

    @Test
    void deprioritizesProviderWithRecentFailures() {
        AiProviderMapper providerMapper = Mockito.mock(AiProviderMapper.class);
        AiCallLogMapper callLogMapper = Mockito.mock(AiCallLogMapper.class);
        AiProvider p1 = newProvider(1L, 10, 1);
        AiProvider p2 = newProvider(2L, 20, 1);
        Mockito.when(providerMapper.selectList(Mockito.any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(p1, p2));
        AiCallLog fail = new AiCallLog();
        fail.setProviderId(1L);
        fail.setSuccess(0);
        fail.setCreatedAt(LocalDateTime.now());
        Mockito.when(callLogMapper.selectList(Mockito.any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(fail, fail, fail, fail));
        AiProviderRouter router = new AiProviderRouter(providerMapper, callLogMapper);
        AiProvider primary = router.selectPrimary();
        assertNotNull(primary);
        assertEquals(2L, primary.getId());
    }

    @Test
    void fallbackSkipsCurrent() {
        AiProviderMapper providerMapper = Mockito.mock(AiProviderMapper.class);
        AiCallLogMapper callLogMapper = Mockito.mock(AiCallLogMapper.class);
        AiProvider p1 = newProvider(1L, 10, 1);
        AiProvider p2 = newProvider(2L, 20, 1);
        Mockito.when(providerMapper.selectList(Mockito.any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(p1, p2));
        Mockito.when(callLogMapper.selectList(Mockito.any(LambdaQueryWrapper.class))).thenReturn(List.of());
        AiProviderRouter router = new AiProviderRouter(providerMapper, callLogMapper);
        assertEquals(2L, router.selectFallback(p1).getId());
        assertNull(router.selectFallback(p2));
    }

    private AiProvider newProvider(long id, int priority, int status) {
        AiProvider p = new AiProvider();
        p.setId(id);
        p.setName("p" + id);
        p.setPriority(priority);
        p.setStatus(status);
        return p;
    }
}
