package com.football.platform.common.audit;

import com.football.platform.common.trace.TraceContext;
import org.slf4j.MDC;

/**
 * 阶段 J-008：业务日志 MDC 工具。
 * 在关键业务链路写入 userId、role、matchId 等上下文，便于排障时关联日志。
 */
public final class LogContext {

    public static final String USER_ID = "userId";
    public static final String ROLE = "role";
    public static final String MATCH_ID = "matchId";
    public static final String AGENT_ID = "agentId";
    public static final String REPORT_ID = "reportId";
    public static final String JOB_CODE = "jobCode";

    private LogContext() {
    }

    public static void put(String key, Object value) {
        if (key == null || value == null) {
            return;
        }
        MDC.put(key, value.toString());
    }

    public static void remove(String key) {
        if (key == null) {
            return;
        }
        MDC.remove(key);
    }

    public static void clear() {
        MDC.clear();
    }

    public static String traceId() {
        return TraceContext.getTraceId();
    }
}