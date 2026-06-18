package com.football.platform.crawler.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.common.web.PageResult;
import com.football.platform.crawler.domain.CrawlerJob;
import com.football.platform.crawler.domain.CrawlerJobRun;
import com.football.platform.crawler.domain.CrawlerJobRunStatus;
import com.football.platform.crawler.infrastructure.mapper.CrawlerJobMapper;
import com.football.platform.crawler.infrastructure.mapper.CrawlerJobRunMapper;
import com.football.platform.crawler.interfaces.dto.CrawlerJobRequest;
import com.football.platform.crawler.interfaces.dto.CrawlerJobResponse;
import com.football.platform.crawler.interfaces.dto.CrawlerJobRunResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CrawlerJobApplicationService {

    private final CrawlerJobMapper crawlerJobMapper;
    private final CrawlerJobRunMapper crawlerJobRunMapper;
    private final CrawlerRunner crawlerRunner;

    public CrawlerJobApplicationService(
            CrawlerJobMapper crawlerJobMapper,
            CrawlerJobRunMapper crawlerJobRunMapper,
            CrawlerRunner crawlerRunner
    ) {
        this.crawlerJobMapper = crawlerJobMapper;
        this.crawlerJobRunMapper = crawlerJobRunMapper;
        this.crawlerRunner = crawlerRunner;
    }

    public List<CrawlerJobResponse> list() {
        return crawlerJobMapper.selectList(new LambdaQueryWrapper<CrawlerJob>()
                        .orderByAsc(CrawlerJob::getPriority)
                        .orderByDesc(CrawlerJob::getUpdatedAt))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public PageResult<CrawlerJobResponse> page(long page, long pageSize, String jobType, Integer enabled) {
        LambdaQueryWrapper<CrawlerJob> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(jobType)) {
            wrapper.eq(CrawlerJob::getJobType, jobType);
        }
        if (enabled != null) {
            wrapper.eq(CrawlerJob::getEnabled, enabled);
        }
        Page<CrawlerJob> result = crawlerJobMapper.selectPage(
                Page.of(Math.max(page, 1), Math.min(Math.max(pageSize, 1), 100)),
                wrapper.orderByAsc(CrawlerJob::getPriority).orderByDesc(CrawlerJob::getUpdatedAt)
        );
        return PageResult.of(
                result.getRecords().stream().map(this::toResponse).toList(),
                result.getCurrent(),
                result.getSize(),
                result.getTotal()
        );
    }

    @Transactional
    public CrawlerJobResponse create(CrawlerJobRequest request) {
        ensureJobCodeAvailable(null, request.jobCode());
        CrawlerJob job = new CrawlerJob();
        fill(job, request);
        crawlerJobMapper.insert(job);
        return toResponse(job);
    }

    @Transactional
    public CrawlerJobResponse update(Long id, CrawlerJobRequest request) {
        CrawlerJob job = getRequired(id);
        ensureJobCodeAvailable(id, request.jobCode());
        fill(job, request);
        crawlerJobMapper.updateById(job);
        return toResponse(job);
    }

    @Transactional
    public CrawlerJobResponse updateStatus(Long id, Integer status) {
        CrawlerJob job = getRequired(id);
        job.setEnabled(status);
        crawlerJobMapper.updateById(job);
        return toResponse(job);
    }

    @Transactional
    public void delete(Long id) {
        CrawlerJob job = getRequired(id);
        crawlerJobMapper.deleteById(job.getId());
    }

    public CrawlerJobRunResponse runNow(Long id) {
        return crawlerRunner.runNow(id, "manual");
    }

    public PageResult<CrawlerJobRunResponse> runs(Long jobId, long page, long pageSize) {
        LambdaQueryWrapper<CrawlerJobRun> wrapper = new LambdaQueryWrapper<>();
        if (jobId != null) {
            wrapper.eq(CrawlerJobRun::getJobId, jobId);
        }
        Page<CrawlerJobRun> result = crawlerJobRunMapper.selectPage(
                Page.of(Math.max(page, 1), Math.min(Math.max(pageSize, 1), 100)),
                wrapper.orderByDesc(CrawlerJobRun::getStartTime)
        );
        return PageResult.of(
                result.getRecords().stream().map(crawlerRunner::toResponse).toList(),
                result.getCurrent(),
                result.getSize(),
                result.getTotal()
        );
    }

    public List<CrawlerJobRunResponse> recentRuns(Long jobId, int limit) {
        LambdaQueryWrapper<CrawlerJobRun> wrapper = new LambdaQueryWrapper<>();
        if (jobId != null) {
            wrapper.eq(CrawlerJobRun::getJobId, jobId);
        }
        return crawlerJobRunMapper.selectList(wrapper
                        .orderByDesc(CrawlerJobRun::getStartTime)
                        .last("LIMIT " + Math.max(1, Math.min(limit, 50))))
                .stream()
                .map(crawlerRunner::toResponse)
                .toList();
    }

    private void fill(CrawlerJob job, CrawlerJobRequest request) {
        job.setJobCode(request.jobCode());
        job.setJobName(request.jobName());
        job.setJobType(request.jobType());
        job.setDataSourceId(request.dataSourceId());
        job.setSearchProviderId(request.searchProviderId());
        job.setCronExpression(request.cronExpression());
        job.setEnabled(request.enabled() == null ? 1 : request.enabled());
        job.setPriority(request.priority() == null ? 100 : request.priority());
        job.setTimeoutSeconds(request.timeoutSeconds() == null ? 60 : request.timeoutSeconds());
        job.setMaxRetry(request.maxRetry() == null ? 2 : request.maxRetry());
        job.setParamsJson(request.paramsJson());
        job.setRemark(request.remark());
        job.setLastRunStatus(CrawlerJobRunStatus.SKIPPED);
    }

    private void ensureJobCodeAvailable(Long id, String jobCode) {
        if (!StringUtils.hasText(jobCode)) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "任务编码不能为空");
        }
        CrawlerJob existing = crawlerJobMapper.selectOne(new LambdaQueryWrapper<CrawlerJob>()
                .eq(CrawlerJob::getJobCode, jobCode)
                .last("LIMIT 1"));
        if (existing != null && (id == null || !existing.getId().equals(id))) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "任务编码已存在");
        }
    }

    private CrawlerJob getRequired(Long id) {
        CrawlerJob job = crawlerJobMapper.selectById(id);
        if (job == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "采集任务不存在");
        }
        return job;
    }

    public CrawlerJobResponse toResponse(CrawlerJob job) {
        return new CrawlerJobResponse(
                job.getId(),
                job.getJobCode(),
                job.getJobName(),
                job.getJobType(),
                job.getDataSourceId(),
                job.getSearchProviderId(),
                job.getCronExpression(),
                job.getEnabled(),
                job.getPriority(),
                job.getTimeoutSeconds(),
                job.getMaxRetry(),
                job.getParamsJson(),
                job.getRemark(),
                job.getLastRunAt(),
                job.getLastRunStatus(),
                job.getLastRunId(),
                job.getCreatedAt(),
                job.getUpdatedAt()
        );
    }
}
