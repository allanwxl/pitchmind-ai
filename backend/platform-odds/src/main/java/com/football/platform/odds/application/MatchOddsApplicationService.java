package com.football.platform.odds.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.match.application.FootballMatchApplicationService;
import com.football.platform.odds.domain.MatchOdds;
import com.football.platform.odds.domain.OddsType;
import com.football.platform.odds.infrastructure.mapper.MatchOddsMapper;
import com.football.platform.odds.interfaces.dto.LatestOddsResponse;
import com.football.platform.odds.interfaces.dto.MatchOddsRequest;
import com.football.platform.odds.interfaces.dto.MatchOddsResponse;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class MatchOddsApplicationService {

    private final MatchOddsMapper matchOddsMapper;
    private final FootballMatchApplicationService footballMatchApplicationService;

    public MatchOddsApplicationService(
            MatchOddsMapper matchOddsMapper,
            FootballMatchApplicationService footballMatchApplicationService
    ) {
        this.matchOddsMapper = matchOddsMapper;
        this.footballMatchApplicationService = footballMatchApplicationService;
    }

    @Transactional
    public MatchOddsResponse create(Long matchId, MatchOddsRequest request) {
        ensureMatchExists(matchId);
        MatchOdds odds = new MatchOdds();
        odds.setMatchId(matchId);
        fill(odds, request);
        matchOddsMapper.insert(odds);
        return toResponse(odds);
    }

    public List<MatchOddsResponse> history(Long matchId, String oddsType) {
        ensureMatchExists(matchId);
        LambdaQueryWrapper<MatchOdds> wrapper = new LambdaQueryWrapper<MatchOdds>()
                .eq(MatchOdds::getMatchId, matchId);
        if (StringUtils.hasText(oddsType)) {
            wrapper.eq(MatchOdds::getOddsType, oddsType);
        }
        return matchOddsMapper.selectList(wrapper
                        .orderByAsc(MatchOdds::getCollectTime)
                        .orderByAsc(MatchOdds::getCreatedAt))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Map<Long, LatestOddsResponse> latestWinDrawWinByMatchIds(List<Long> matchIds) {
        if (matchIds == null || matchIds.isEmpty()) {
            return Map.of();
        }
        List<MatchOdds> records = matchOddsMapper.selectList(new LambdaQueryWrapper<MatchOdds>()
                .in(MatchOdds::getMatchId, matchIds)
                .eq(MatchOdds::getOddsType, OddsType.WIN_DRAW_WIN)
                .orderByDesc(MatchOdds::getCollectTime)
                .orderByDesc(MatchOdds::getCreatedAt));
        Map<Long, LatestOddsResponse> latest = new LinkedHashMap<>();
        for (MatchOdds odds : records) {
            latest.putIfAbsent(odds.getMatchId(), toLatestResponse(odds));
        }
        return latest;
    }

    public LatestOddsResponse latestWinDrawWin(Long matchId) {
        ensureMatchExists(matchId);
        MatchOdds odds = matchOddsMapper.selectOne(new LambdaQueryWrapper<MatchOdds>()
                .eq(MatchOdds::getMatchId, matchId)
                .eq(MatchOdds::getOddsType, OddsType.WIN_DRAW_WIN)
                .orderByDesc(MatchOdds::getCollectTime)
                .orderByDesc(MatchOdds::getCreatedAt)
                .last("LIMIT 1"));
        return odds == null ? null : toLatestResponse(odds);
    }

    private void fill(MatchOdds odds, MatchOddsRequest request) {
        odds.setOddsType(request.oddsType());
        odds.setMarketName(request.marketName());
        odds.setHomeWin(request.homeWin());
        odds.setDraw(request.draw());
        odds.setAwayWin(request.awayWin());
        odds.setHomeLine(request.homeLine());
        odds.setAwayLine(request.awayLine());
        odds.setHandicap(request.handicap());
        odds.setOverUnderLine(request.overUnderLine());
        odds.setOverOdds(request.overOdds());
        odds.setUnderOdds(request.underOdds());
        odds.setSource(request.source());
        odds.setChangeDirection(request.changeDirection());
        odds.setCollectTime(request.collectTime());
    }

    private void ensureMatchExists(Long matchId) {
        if (!footballMatchApplicationService.exists(matchId)) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "比赛不存在");
        }
    }

    private MatchOddsResponse toResponse(MatchOdds odds) {
        return new MatchOddsResponse(
                odds.getId(),
                odds.getMatchId(),
                odds.getOddsType(),
                odds.getMarketName(),
                odds.getHomeWin(),
                odds.getDraw(),
                odds.getAwayWin(),
                odds.getHomeLine(),
                odds.getAwayLine(),
                odds.getHandicap(),
                odds.getOverUnderLine(),
                odds.getOverOdds(),
                odds.getUnderOdds(),
                odds.getSource(),
                odds.getChangeDirection(),
                odds.getCollectTime(),
                odds.getCreatedAt()
        );
    }

    private LatestOddsResponse toLatestResponse(MatchOdds odds) {
        return new LatestOddsResponse(
                odds.getMatchId(),
                odds.getOddsType(),
                odds.getMarketName(),
                odds.getHomeWin(),
                odds.getDraw(),
                odds.getAwayWin(),
                odds.getHomeLine(),
                odds.getAwayLine(),
                odds.getHandicap(),
                odds.getOverUnderLine(),
                odds.getOverOdds(),
                odds.getUnderOdds(),
                odds.getSource(),
                odds.getChangeDirection(),
                odds.getCollectTime()
        );
    }
}
