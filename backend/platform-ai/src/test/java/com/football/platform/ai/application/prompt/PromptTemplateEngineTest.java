package com.football.platform.ai.application.prompt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.system.domain.AnalysisTemplate;
import com.football.platform.system.infrastructure.mapper.AnalysisTemplateMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class PromptTemplateEngineTest {

    @Test
    void renderSubstitutesVariables() {
        AnalysisTemplateMapper mapper = Mockito.mock(AnalysisTemplateMapper.class);
        PromptTemplateEngine engine = new PromptTemplateEngine(mapper);
        String template = "Hello ${name}, your id is ${id}.";
        String result = engine.render(template, Map.of("name", "Alice", "id", 42));
        assertEquals("Hello Alice, your id is 42.", result);
    }

    @Test
    void renderHandlesNullValues() {
        AnalysisTemplateMapper mapper = Mockito.mock(AnalysisTemplateMapper.class);
        PromptTemplateEngine engine = new PromptTemplateEngine(mapper);
        String result = engine.render("X=${x}", Map.of("x", (Object) null));
        assertEquals("X=", result);
    }

    @Test
    void renderHandlesListValues() {
        AnalysisTemplateMapper mapper = Mockito.mock(AnalysisTemplateMapper.class);
        PromptTemplateEngine engine = new PromptTemplateEngine(mapper);
        String result = engine.render("Items:\n${list}", Map.of("list", List.of("a", "b", "c")));
        assertTrue(result.contains("- a"));
        assertTrue(result.contains("- b"));
        assertTrue(result.contains("- c"));
    }

    @Test
    void selectDefaultPromptFallsBackToLatestWhenNoDefault() {
        AnalysisTemplateMapper mapper = Mockito.mock(AnalysisTemplateMapper.class);
        AnalysisTemplate t = new AnalysisTemplate();
        t.setContent("default prompt");
        t.setDefaultFlag(0);
        t.setVersion(2);
        Mockito.when(mapper.selectList(Mockito.any(LambdaQueryWrapper.class))).thenReturn(List.of(t));
        PromptTemplateEngine engine = new PromptTemplateEngine(mapper);
        assertEquals("default prompt", engine.selectDefaultPrompt("system", "match_report"));
    }

    @Test
    void selectDefaultPromptReturnsNullWhenEmpty() {
        AnalysisTemplateMapper mapper = Mockito.mock(AnalysisTemplateMapper.class);
        Mockito.when(mapper.selectList(Mockito.any(LambdaQueryWrapper.class))).thenReturn(List.of());
        PromptTemplateEngine engine = new PromptTemplateEngine(mapper);
        assertEquals(null, engine.selectDefaultPrompt("system", "match_report"));
    }
}
