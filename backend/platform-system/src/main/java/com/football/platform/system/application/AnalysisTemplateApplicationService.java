package com.football.platform.system.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.system.domain.AnalysisTemplate;
import com.football.platform.system.infrastructure.mapper.AnalysisTemplateMapper;
import com.football.platform.system.interfaces.dto.AnalysisTemplateRequest;
import com.football.platform.system.interfaces.dto.AnalysisTemplateResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AnalysisTemplateApplicationService {

    private final AnalysisTemplateMapper analysisTemplateMapper;

    public AnalysisTemplateApplicationService(AnalysisTemplateMapper analysisTemplateMapper) {
        this.analysisTemplateMapper = analysisTemplateMapper;
    }

    public List<AnalysisTemplateResponse> list(String templateType, String scene, Integer status) {
        LambdaQueryWrapper<AnalysisTemplate> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(templateType)) {
            wrapper.eq(AnalysisTemplate::getTemplateType, templateType);
        }
        if (StringUtils.hasText(scene)) {
            wrapper.eq(AnalysisTemplate::getScene, scene);
        }
        if (status != null) {
            wrapper.eq(AnalysisTemplate::getStatus, status);
        }
        return analysisTemplateMapper.selectList(wrapper
                        .orderByDesc(AnalysisTemplate::getDefaultFlag)
                        .orderByAsc(AnalysisTemplate::getTemplateType)
                        .orderByAsc(AnalysisTemplate::getScene)
                        .orderByDesc(AnalysisTemplate::getVersion)
                        .orderByDesc(AnalysisTemplate::getUpdatedAt))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AnalysisTemplateResponse create(AnalysisTemplateRequest request) {
        AnalysisTemplate template = new AnalysisTemplate();
        fill(template, request);
        analysisTemplateMapper.insert(template);
        ensureSingleDefault(template);
        return toResponse(template);
    }

    @Transactional
    public AnalysisTemplateResponse update(Long id, AnalysisTemplateRequest request) {
        AnalysisTemplate template = getRequired(id);
        fill(template, request);
        analysisTemplateMapper.updateById(template);
        ensureSingleDefault(template);
        return toResponse(template);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        AnalysisTemplate template = getRequired(id);
        template.setStatus(status);
        if (Integer.valueOf(0).equals(status)) {
            template.setDefaultFlag(0);
        }
        analysisTemplateMapper.updateById(template);
    }

    @Transactional
    public AnalysisTemplateResponse setDefault(Long id) {
        AnalysisTemplate template = getRequired(id);
        if (!Integer.valueOf(1).equals(template.getStatus())) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "停用模板不能设为默认");
        }
        template.setDefaultFlag(1);
        analysisTemplateMapper.updateById(template);
        ensureSingleDefault(template);
        return toResponse(template);
    }

    private void fill(AnalysisTemplate template, AnalysisTemplateRequest request) {
        template.setName(request.name());
        template.setTemplateType(request.templateType());
        template.setScene(request.scene());
        template.setTitle(request.title());
        template.setContent(request.content());
        template.setVariablesJson(request.variablesJson());
        template.setOutputFormat(request.outputFormat());
        template.setVersion(request.version());
        template.setDefaultFlag(request.defaultFlag());
        template.setStatus(request.status());
        template.setRemark(request.remark());
    }

    private void ensureSingleDefault(AnalysisTemplate template) {
        if (!Integer.valueOf(1).equals(template.getDefaultFlag()) || !Integer.valueOf(1).equals(template.getStatus())) {
            return;
        }
        List<AnalysisTemplate> defaults = analysisTemplateMapper.selectList(new LambdaQueryWrapper<AnalysisTemplate>()
                .eq(AnalysisTemplate::getTemplateType, template.getTemplateType())
                .eq(AnalysisTemplate::getScene, template.getScene())
                .eq(AnalysisTemplate::getDefaultFlag, 1)
                .ne(AnalysisTemplate::getId, template.getId()));
        for (AnalysisTemplate item : defaults) {
            item.setDefaultFlag(0);
            analysisTemplateMapper.updateById(item);
        }
    }

    private AnalysisTemplate getRequired(Long id) {
        AnalysisTemplate template = analysisTemplateMapper.selectById(id);
        if (template == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "分析模板不存在");
        }
        return template;
    }

    private AnalysisTemplateResponse toResponse(AnalysisTemplate template) {
        return new AnalysisTemplateResponse(
                template.getId(),
                template.getName(),
                template.getTemplateType(),
                template.getScene(),
                template.getTitle(),
                template.getContent(),
                template.getVariablesJson(),
                template.getOutputFormat(),
                template.getVersion(),
                template.getDefaultFlag(),
                template.getStatus(),
                template.getRemark(),
                template.getCreatedAt(),
                template.getUpdatedAt()
        );
    }
}
