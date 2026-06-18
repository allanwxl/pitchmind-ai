package com.football.platform.ai.application.prompt;

import com.football.platform.system.domain.AnalysisTemplate;
import com.football.platform.system.infrastructure.mapper.AnalysisTemplateMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class PromptTemplateEngine {

    private final AnalysisTemplateMapper analysisTemplateMapper;

    public PromptTemplateEngine(AnalysisTemplateMapper analysisTemplateMapper) {
        this.analysisTemplateMapper = analysisTemplateMapper;
    }

    public String render(String template, Map<String, Object> variables) {
        if (!StringUtils.hasText(template)) {
            return "";
        }
        if (variables == null || variables.isEmpty()) {
            return template;
        }
        String rendered = template;
        for (Map.Entry<String, Object> entry : variables.entrySet()) {
            String placeholder = "${" + entry.getKey() + "}";
            rendered = rendered.replace(placeholder, stringify(entry.getValue()));
        }
        return rendered;
    }

    public String selectDefaultPrompt(String templateType, String scene) {
        if (!StringUtils.hasText(templateType) || !StringUtils.hasText(scene)) {
            return null;
        }
        List<AnalysisTemplate> templates = analysisTemplateMapper.selectList(new LambdaQueryWrapper<AnalysisTemplate>()
                .eq(AnalysisTemplate::getTemplateType, templateType)
                .eq(AnalysisTemplate::getScene, scene)
                .eq(AnalysisTemplate::getStatus, 1)
                .eq(AnalysisTemplate::getDefaultFlag, 1)
                .orderByDesc(AnalysisTemplate::getVersion)
                .last("LIMIT 1"));
        if (templates.isEmpty()) {
            templates = analysisTemplateMapper.selectList(new LambdaQueryWrapper<AnalysisTemplate>()
                    .eq(AnalysisTemplate::getTemplateType, templateType)
                    .eq(AnalysisTemplate::getScene, scene)
                    .eq(AnalysisTemplate::getStatus, 1)
                    .orderByDesc(AnalysisTemplate::getVersion)
                    .last("LIMIT 1"));
        }
        if (templates.isEmpty()) {
            return null;
        }
        return templates.get(0).getContent();
    }

    public String selectLatestPrompt(String templateType, String scene) {
        if (!StringUtils.hasText(templateType) || !StringUtils.hasText(scene)) {
            return null;
        }
        List<AnalysisTemplate> templates = analysisTemplateMapper.selectList(new LambdaQueryWrapper<AnalysisTemplate>()
                .eq(AnalysisTemplate::getTemplateType, templateType)
                .eq(AnalysisTemplate::getScene, scene)
                .eq(AnalysisTemplate::getStatus, 1)
                .orderByDesc(AnalysisTemplate::getVersion)
                .orderByDesc(AnalysisTemplate::getUpdatedAt)
                .last("LIMIT 1"));
        return templates.isEmpty() ? null : templates.get(0).getContent();
    }

    private String stringify(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof String string) {
            return string;
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        if (value instanceof List<?> list) {
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) {
                    builder.append('\n');
                }
                builder.append("- ").append(stringify(list.get(i)));
            }
            return builder.toString();
        }
        return value.toString();
    }
}
