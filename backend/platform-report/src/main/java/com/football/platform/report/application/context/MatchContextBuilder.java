package com.football.platform.report.application.context;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.match.application.FootballMatchApplicationService;
import com.football.platform.match.domain.FootballMatch;
import com.football.platform.match.domain.MatchNews;
import com.football.platform.match.domain.PlayerInjury;
import com.football.platform.match.infrastructure.mapper.MatchNewsMapper;
import com.football.platform.match.infrastructure.mapper.PlayerInjuryMapper;
import com.football.platform.match.interfaces.dto.MatchResponse;
import com.football.platform.odds.application.MatchOddsApplicationService;
import com.football.platform.odds.infrastructure.mapper.MatchOddsMapper;
import com.football.platform.odds.interfaces.dto.LatestOddsResponse;
import com.football.platform.odds.interfaces.dto.MatchOddsResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class MatchContextBuilder {

    private static final BigDecimal MOVEMENT_THRESHOLD = new BigDecimal("0.15");
    private static final int MAX_NEWS = 10;
    private static final int MAX_INJURIES = 10;

    private final FootballMatchApplicationService matchApplicationService;
    private final MatchOddsApplicationService oddsApplicationService;
    private final MatchNewsMapper matchNewsMapper;
    private final PlayerInjuryMapper playerInjuryMapper;
    private final MatchOddsMapper matchOddsMapper;

    public MatchContextBuilder(
            FootballMatchApplicationService matchApplicationService,
            MatchOddsApplicationService oddsApplicationService,
            MatchNewsMapper matchNewsMapper,
            PlayerInjuryMapper playerInjuryMapper,
            MatchOddsMapper matchOddsMapper
    ) {
        this.matchApplicationService = matchApplicationService;
        this.oddsApplicationService = oddsApplicationService;
        this.matchNewsMapper = matchNewsMapper;
        this.playerInjuryMapper = playerInjuryMapper;
        this.matchOddsMapper = matchOddsMapper;
    }

    public MatchContext build(Long matchId) {
        MatchResponse match = matchApplicationService.get(matchId);
        List<MatchOddsResponse> oddsHistory = oddsApplicationService.history(matchId, null);
        LatestOddsResponse latest = oddsApplicationService.latestWinDrawWin(matchId);
        List<MatchNews> news = matchNewsMapper.selectList(new LambdaQueryWrapper<MatchNews>()
                .eq(MatchNews::getMatchId, matchId)
                .orderByDesc(MatchNews::getPublishedAt)
                .orderByDesc(MatchNews::getCreatedAt)
                .last("LIMIT " + MAX_NEWS));
        List<PlayerInjury> injuries = playerInjuryMapper.selectList(new LambdaQueryWrapper<PlayerInjury>()
                .eq(PlayerInjury::getMatchId, matchId)
                .orderByDesc(PlayerInjury::getImpactLevel)
                .orderByDesc(PlayerInjury::getUpdatedAt)
                .last("LIMIT " + MAX_INJURIES));
        OddsMovement movement = detectMovement(matchId, oddsHistory, latest);

        StringBuilder text = new StringBuilder();
        text.append("比赛信息：\n")
                .append("- 赛事：").append(match.leagueName()).append('\n')
                .append("- 赛季：").append(match.season()).append('\n')
                .append("- 时间：").append(match.matchTime()).append('\n')
                .append("- 主队：").append(match.homeTeam()).append('\n')
                .append("- 客队：").append(match.awayTeam()).append('\n')
                .append("- 状态：").append(match.status()).append('\n')
                .append("- 比分：")
                .append(match.homeScore() == null ? "-" : match.homeScore())
                .append(":")
                .append(match.awayScore() == null ? "-" : match.awayScore())
                .append('\n');
        appendOdds(text, oddsHistory, latest, movement);
        appendNews(text, news);
        appendInjuries(text, injuries);
        appendGuidance(text, movement);
        return new MatchContext(match, text.toString(), movement, news.size(), injuries.size());
    }

    private void appendOdds(StringBuilder builder, List<MatchOddsResponse> oddsHistory, LatestOddsResponse latest, OddsMovement movement) {
        builder.append("\n赔率历史：\n");
        if (oddsHistory.isEmpty()) {
            builder.append("- 暂无赔率数据\n");
        } else {
            for (MatchOddsResponse odds : oddsHistory) {
                builder.append("- ")
                        .append(odds.collectTime())
                        .append(" | ")
                        .append(odds.oddsType())
                        .append(" | 主胜 ")
                        .append(odds.homeWin())
                        .append(" | 平 ")
                        .append(odds.draw())
                        .append(" | 客胜 ")
                        .append(odds.awayWin())
                        .append(" | 让球 ")
                        .append(odds.handicap())
                        .append(" | 大小球 ")
                        .append(odds.overUnderLine())
                        .append(" | 来源 ")
                        .append(odds.source())
                        .append(" | 变化 ")
                        .append(odds.changeDirection())
                        .append('\n');
            }
        }
        if (latest != null) {
            builder.append("最新盘口：主胜 ").append(latest.homeWin())
                    .append(" | 平 ").append(latest.draw())
                    .append(" | 客胜 ").append(latest.awayWin()).append('\n');
        }
        if (movement != null && movement.isAbnormal()) {
            builder.append("⚠ 赔率异常波动：")
                    .append(movement.summary())
                    .append('\n');
        }
    }

    private void appendNews(StringBuilder builder, List<MatchNews> news) {
        builder.append("\n新闻与情报：\n");
        if (news.isEmpty()) {
            builder.append("- 暂无新闻数据\n");
            return;
        }
        for (MatchNews item : news) {
            builder.append("- [")
                    .append(item.getSentiment() == null ? "neutral" : item.getSentiment())
                    .append('/')
                    .append(item.getImpactLevel() == null ? "low" : item.getImpactLevel())
                    .append("] ")
                    .append(item.getTitle())
                    .append(item.getSummary() == null ? "" : "（" + item.getSummary() + "）")
                    .append(" 来源 ").append(item.getSource() == null ? "unknown" : item.getSource())
                    .append('\n');
        }
    }

    private void appendInjuries(StringBuilder builder, List<PlayerInjury> injuries) {
        builder.append("\n伤停与缺阵：\n");
        if (injuries.isEmpty()) {
            builder.append("- 暂无伤停数据\n");
            return;
        }
        for (PlayerInjury injury : injuries) {
            builder.append("- [")
                    .append(injury.getImpactLevel() == null ? "medium" : injury.getImpactLevel())
                    .append("] ")
                    .append(injury.getPlayerName())
                    .append(injury.getReason() == null ? "" : "（" + injury.getReason() + "）")
                    .append(" 状态 ").append(injury.getStatus() == null ? "out" : injury.getStatus())
                    .append('\n');
        }
    }

    private void appendGuidance(StringBuilder builder, OddsMovement movement) {
        builder.append("\n请输出结构化分析，包含基础面、赔率变化、新闻与伤停、概率判断、比分预测、冷门风险和理性风险提示。")
                .append("避免使用必中、稳赚、包赔、重仓等诱导性表述。")
                .append("如有赔率异常或核心球员伤停，请在风险评估中明确指出。");
    }

    private OddsMovement detectMovement(Long matchId, List<MatchOddsResponse> oddsHistory, LatestOddsResponse latest) {
        if (latest == null || oddsHistory.size() < 2) {
            return new OddsMovement(false, "样本不足", new LinkedHashMap<>());
        }
        MatchOddsResponse earliest = oddsHistory.get(0);
        Map<String, BigDecimal> changes = new LinkedHashMap<>();
        boolean abnormal = false;
        if (earliest.homeWin() != null && latest.homeWin() != null) {
            BigDecimal change = delta(earliest.homeWin(), latest.homeWin());
            changes.put("homeWin", change);
            if (change.abs().compareTo(MOVEMENT_THRESHOLD) > 0) {
                abnormal = true;
            }
        }
        if (earliest.draw() != null && latest.draw() != null) {
            BigDecimal change = delta(earliest.draw(), latest.draw());
            changes.put("draw", change);
            if (change.abs().compareTo(MOVEMENT_THRESHOLD) > 0) {
                abnormal = true;
            }
        }
        if (earliest.awayWin() != null && latest.awayWin() != null) {
            BigDecimal change = delta(earliest.awayWin(), latest.awayWin());
            changes.put("awayWin", change);
            if (change.abs().compareTo(MOVEMENT_THRESHOLD) > 0) {
                abnormal = true;
            }
        }
        StringBuilder summary = new StringBuilder();
        changes.forEach((key, value) -> {
            if (value.abs().compareTo(MOVEMENT_THRESHOLD) > 0) {
                if (summary.length() > 0) {
                    summary.append("；");
                }
                summary.append(key).append(value.setScale(2, RoundingMode.HALF_UP));
            }
        });
        return new OddsMovement(abnormal, summary.length() == 0 ? "未触发阈值" : summary.toString(), changes);
    }

    private BigDecimal delta(BigDecimal from, BigDecimal to) {
        if (from == null || to == null || from.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return to.subtract(from).divide(from, 4, RoundingMode.HALF_UP);
    }
}
