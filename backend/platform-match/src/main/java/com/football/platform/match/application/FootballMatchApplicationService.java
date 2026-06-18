package com.football.platform.match.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.common.web.PageResult;
import com.football.platform.match.domain.FootballMatch;
import com.football.platform.match.infrastructure.mapper.FootballMatchMapper;
import com.football.platform.match.interfaces.dto.MatchQuery;
import com.football.platform.match.interfaces.dto.MatchRequest;
import com.football.platform.match.interfaces.dto.MatchResponse;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class FootballMatchApplicationService {

    private final FootballMatchMapper footballMatchMapper;

    public FootballMatchApplicationService(FootballMatchMapper footballMatchMapper) {
        this.footballMatchMapper = footballMatchMapper;
    }

    public PageResult<MatchResponse> page(MatchQuery query) {
        Page<FootballMatch> page = footballMatchMapper.selectPage(
                Page.of(query.normalizedPage(), query.normalizedPageSize()),
                buildQuery(query)
        );
        List<MatchResponse> items = page.getRecords().stream().map(this::toResponse).toList();
        return PageResult.of(items, page.getCurrent(), page.getSize(), page.getTotal());
    }

    public MatchResponse get(Long id) {
        return toResponse(getRequired(id));
    }

    public boolean exists(Long id) {
        return footballMatchMapper.selectById(id) != null;
    }

    @Transactional
    public MatchResponse create(MatchRequest request) {
        FootballMatch match = new FootballMatch();
        fill(match, request);
        footballMatchMapper.insert(match);
        return toResponse(match);
    }

    @Transactional
    public MatchResponse update(Long id, MatchRequest request) {
        FootballMatch match = getRequired(id);
        fill(match, request);
        footballMatchMapper.updateById(match);
        return toResponse(match);
    }

    @Transactional
    public void delete(Long id) {
        FootballMatch match = getRequired(id);
        footballMatchMapper.deleteById(match.getId());
    }

    private LambdaQueryWrapper<FootballMatch> buildQuery(MatchQuery query) {
        LambdaQueryWrapper<FootballMatch> wrapper = new LambdaQueryWrapper<>();
        if (query.date() != null) {
            LocalDateTime start = query.date().atStartOfDay();
            wrapper.ge(FootballMatch::getMatchTime, start)
                    .lt(FootballMatch::getMatchTime, start.plusDays(1));
        }
        if (StringUtils.hasText(query.leagueName())) {
            wrapper.like(FootballMatch::getLeagueName, query.leagueName());
        }
        if (query.teamId() != null) {
            wrapper.and(inner -> inner.eq(FootballMatch::getHomeTeamId, query.teamId())
                    .or()
                    .eq(FootballMatch::getAwayTeamId, query.teamId()));
        }
        if (StringUtils.hasText(query.status())) {
            wrapper.eq(FootballMatch::getStatus, query.status());
        }
        return wrapper.orderByDesc(FootballMatch::getMatchTime)
                .orderByDesc(FootballMatch::getUpdatedAt);
    }

    private void fill(FootballMatch match, MatchRequest request) {
        match.setExternalId(request.externalId());
        match.setLeagueId(request.leagueId());
        match.setLeagueName(request.leagueName());
        match.setSeason(request.season());
        match.setMatchTime(request.matchTime());
        match.setHomeTeamId(request.homeTeamId());
        match.setAwayTeamId(request.awayTeamId());
        match.setHomeTeam(request.homeTeam());
        match.setAwayTeam(request.awayTeam());
        match.setStatus(request.status());
        match.setHomeScore(request.homeScore());
        match.setAwayScore(request.awayScore());
    }

    private FootballMatch getRequired(Long id) {
        FootballMatch match = footballMatchMapper.selectById(id);
        if (match == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "比赛不存在");
        }
        return match;
    }

    private MatchResponse toResponse(FootballMatch match) {
        return new MatchResponse(
                match.getId(),
                match.getExternalId(),
                match.getLeagueId(),
                match.getLeagueName(),
                match.getSeason(),
                match.getMatchTime(),
                match.getHomeTeamId(),
                match.getAwayTeamId(),
                match.getHomeTeam(),
                match.getAwayTeam(),
                match.getStatus(),
                match.getHomeScore(),
                match.getAwayScore(),
                match.getCreatedAt(),
                match.getUpdatedAt()
        );
    }
}
