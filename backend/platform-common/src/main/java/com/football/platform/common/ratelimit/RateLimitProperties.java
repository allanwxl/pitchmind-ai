package com.football.platform.common.ratelimit;

import java.util.List;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "platform.rate-limit")
public class RateLimitProperties {

    private boolean enabled = true;
    private int windowSeconds = 60;
    private List<Rule> rules = List.of();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getWindowSeconds() {
        return windowSeconds;
    }

    public void setWindowSeconds(int windowSeconds) {
        this.windowSeconds = windowSeconds;
    }

    public List<Rule> getRules() {
        return rules;
    }

    public void setRules(List<Rule> rules) {
        this.rules = rules == null ? List.of() : rules;
    }

    public static class Rule {
        private String method = "POST";
        private String path;
        private int limit;

        public String getMethod() {
            return method;
        }

        public void setMethod(String method) {
            this.method = method;
        }

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }

        public int getLimit() {
            return limit;
        }

        public void setLimit(int limit) {
            this.limit = limit;
        }
    }

    public Map<String, Integer> asMap() {
        Map<String, Integer> map = new java.util.HashMap<>();
        for (Rule rule : rules) {
            if (rule.getPath() == null || rule.getLimit() <= 0) {
                continue;
            }
            map.put(rule.getMethod().toUpperCase() + " " + rule.getPath(), rule.getLimit());
        }
        return map;
    }
}