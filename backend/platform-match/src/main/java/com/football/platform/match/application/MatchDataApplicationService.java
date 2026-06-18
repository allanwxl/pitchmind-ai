package com.football.platform.match.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.common.web.PageResult;
import com.football.platform.match.domain.FootballLeague;
import com.football.platform.match.domain.FootballPlayer;
import com.football.platform.match.domain.FootballTeam;
import com.football.platform.match.domain.HeadToHeadRecord;
import com.football.platform.match.domain.MatchNews;
import com.football.platform.match.domain.PlayerInjury;
import com.football.platform.match.domain.TeamRecentForm;
import com.football.platform.match.infrastructure.mapper.FootballLeagueMapper;
import com.football.platform.match.infrastructure.mapper.FootballPlayerMapper;
import com.football.platform.match.infrastructure.mapper.FootballTeamMapper;
import com.football.platform.match.infrastructure.mapper.HeadToHeadRecordMapper;
import com.football.platform.match.infrastructure.mapper.MatchNewsMapper;
import com.football.platform.match.infrastructure.mapper.PlayerInjuryMapper;
import com.football.platform.match.infrastructure.mapper.TeamRecentFormMapper;
import com.football.platform.match.interfaces.dto.HeadToHeadRequest;
import com.football.platform.match.interfaces.dto.HeadToHeadResponse;
import com.football.platform.match.interfaces.dto.InjuryRequest;
import com.football.platform.match.interfaces.dto.InjuryResponse;
import com.football.platform.match.interfaces.dto.LeagueRequest;
import com.football.platform.match.interfaces.dto.LeagueResponse;
import com.football.platform.match.interfaces.dto.MatchDataBundleResponse;
import com.football.platform.match.interfaces.dto.MatchResponse;
import com.football.platform.match.interfaces.dto.NewsRequest;
import com.football.platform.match.interfaces.dto.NewsResponse;
import com.football.platform.match.interfaces.dto.PlayerRequest;
import com.football.platform.match.interfaces.dto.PlayerResponse;
import com.football.platform.match.interfaces.dto.RecentFormRequest;
import com.football.platform.match.interfaces.dto.RecentFormResponse;
import com.football.platform.match.interfaces.dto.TeamRequest;
import com.football.platform.match.interfaces.dto.TeamResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class MatchDataApplicationService {

    private static final int ENABLED = 1;

    private final FootballLeagueMapper leagueMapper;
    private final FootballTeamMapper teamMapper;
    private final FootballPlayerMapper playerMapper;
    private final PlayerInjuryMapper injuryMapper;
    private final MatchNewsMapper newsMapper;
    private final HeadToHeadRecordMapper headToHeadMapper;
    private final TeamRecentFormMapper recentFormMapper;
    private final FootballMatchApplicationService footballMatchApplicationService;

    public MatchDataApplicationService(
            FootballLeagueMapper leagueMapper,
            FootballTeamMapper teamMapper,
            FootballPlayerMapper playerMapper,
            PlayerInjuryMapper injuryMapper,
            MatchNewsMapper newsMapper,
            HeadToHeadRecordMapper headToHeadMapper,
            TeamRecentFormMapper recentFormMapper,
            FootballMatchApplicationService footballMatchApplicationService
    ) {
        this.leagueMapper = leagueMapper;
        this.teamMapper = teamMapper;
        this.playerMapper = playerMapper;
        this.injuryMapper = injuryMapper;
        this.newsMapper = newsMapper;
        this.headToHeadMapper = headToHeadMapper;
        this.recentFormMapper = recentFormMapper;
        this.footballMatchApplicationService = footballMatchApplicationService;
    }

    public PageResult<LeagueResponse> leagues(Long page, Long pageSize, String keyword) {
        LambdaQueryWrapper<FootballLeague> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(inner -> inner.like(FootballLeague::getName, keyword)
                    .or()
                    .like(FootballLeague::getCountry, keyword));
        }
        Page<FootballLeague> result = leagueMapper.selectPage(Page.of(normalizedPage(page), normalizedPageSize(pageSize)),
                wrapper.orderByAsc(FootballLeague::getCountry).orderByAsc(FootballLeague::getName));
        return PageResult.of(result.getRecords().stream().map(this::toLeagueResponse).toList(),
                result.getCurrent(), result.getSize(), result.getTotal());
    }

    public List<LeagueResponse> activeLeagues() {
        return leagueMapper.selectList(new LambdaQueryWrapper<FootballLeague>()
                        .eq(FootballLeague::getStatus, ENABLED)
                        .orderByAsc(FootballLeague::getCountry)
                        .orderByAsc(FootballLeague::getName))
                .stream()
                .map(this::toLeagueResponse)
                .toList();
    }

    @Transactional
    public LeagueResponse createLeague(LeagueRequest request) {
        FootballLeague league = new FootballLeague();
        fillLeague(league, request);
        leagueMapper.insert(league);
        return toLeagueResponse(league);
    }

    @Transactional
    public LeagueResponse updateLeague(Long id, LeagueRequest request) {
        FootballLeague league = getLeagueRequired(id);
        fillLeague(league, request);
        leagueMapper.updateById(league);
        return toLeagueResponse(league);
    }

    @Transactional
    public void deleteLeague(Long id) {
        leagueMapper.deleteById(getLeagueRequired(id).getId());
    }

    public PageResult<TeamResponse> teams(Long page, Long pageSize, Long leagueId, String keyword) {
        LambdaQueryWrapper<FootballTeam> wrapper = new LambdaQueryWrapper<>();
        if (leagueId != null) {
            wrapper.eq(FootballTeam::getLeagueId, leagueId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(inner -> inner.like(FootballTeam::getName, keyword)
                    .or()
                    .like(FootballTeam::getShortName, keyword)
                    .or()
                    .like(FootballTeam::getCountry, keyword));
        }
        Page<FootballTeam> result = teamMapper.selectPage(Page.of(normalizedPage(page), normalizedPageSize(pageSize)),
                wrapper.orderByAsc(FootballTeam::getLeagueId).orderByAsc(FootballTeam::getRanking).orderByAsc(FootballTeam::getName));
        return PageResult.of(result.getRecords().stream().map(this::toTeamResponse).toList(),
                result.getCurrent(), result.getSize(), result.getTotal());
    }

    public List<TeamResponse> activeTeams(Long leagueId, String keyword) {
        LambdaQueryWrapper<FootballTeam> wrapper = new LambdaQueryWrapper<FootballTeam>()
                .eq(FootballTeam::getStatus, ENABLED);
        if (leagueId != null) {
            wrapper.eq(FootballTeam::getLeagueId, leagueId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(FootballTeam::getName, keyword);
        }
        return teamMapper.selectList(wrapper.orderByAsc(FootballTeam::getRanking).orderByAsc(FootballTeam::getName).last("LIMIT 200"))
                .stream()
                .map(this::toTeamResponse)
                .toList();
    }

    @Transactional
    public TeamResponse createTeam(TeamRequest request) {
        FootballTeam team = new FootballTeam();
        fillTeam(team, request);
        teamMapper.insert(team);
        return toTeamResponse(team);
    }

    @Transactional
    public TeamResponse updateTeam(Long id, TeamRequest request) {
        FootballTeam team = getTeamRequired(id);
        fillTeam(team, request);
        teamMapper.updateById(team);
        return toTeamResponse(team);
    }

    @Transactional
    public void deleteTeam(Long id) {
        teamMapper.deleteById(getTeamRequired(id).getId());
    }

    public PageResult<PlayerResponse> players(Long page, Long pageSize, Long teamId, String keyword) {
        LambdaQueryWrapper<FootballPlayer> wrapper = new LambdaQueryWrapper<>();
        if (teamId != null) {
            wrapper.eq(FootballPlayer::getTeamId, teamId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(FootballPlayer::getName, keyword);
        }
        Page<FootballPlayer> result = playerMapper.selectPage(Page.of(normalizedPage(page), normalizedPageSize(pageSize)),
                wrapper.orderByAsc(FootballPlayer::getTeamId).orderByAsc(FootballPlayer::getShirtNumber));
        return PageResult.of(result.getRecords().stream().map(this::toPlayerResponse).toList(),
                result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Transactional
    public PlayerResponse createPlayer(PlayerRequest request) {
        FootballPlayer player = new FootballPlayer();
        fillPlayer(player, request);
        playerMapper.insert(player);
        return toPlayerResponse(player);
    }

    @Transactional
    public PlayerResponse updatePlayer(Long id, PlayerRequest request) {
        FootballPlayer player = getPlayerRequired(id);
        fillPlayer(player, request);
        playerMapper.updateById(player);
        return toPlayerResponse(player);
    }

    @Transactional
    public void deletePlayer(Long id) {
        playerMapper.deleteById(getPlayerRequired(id).getId());
    }

    public PageResult<InjuryResponse> injuries(Long page, Long pageSize, Long matchId, Long teamId) {
        LambdaQueryWrapper<PlayerInjury> wrapper = new LambdaQueryWrapper<>();
        if (matchId != null) {
            wrapper.eq(PlayerInjury::getMatchId, matchId);
        }
        if (teamId != null) {
            wrapper.eq(PlayerInjury::getTeamId, teamId);
        }
        Page<PlayerInjury> result = injuryMapper.selectPage(Page.of(normalizedPage(page), normalizedPageSize(pageSize)),
                wrapper.orderByDesc(PlayerInjury::getUpdatedAt));
        return PageResult.of(result.getRecords().stream().map(this::toInjuryResponse).toList(),
                result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Transactional
    public InjuryResponse createInjury(InjuryRequest request) {
        ensureMatchExists(request.matchId());
        PlayerInjury injury = new PlayerInjury();
        fillInjury(injury, request);
        injuryMapper.insert(injury);
        return toInjuryResponse(injury);
    }

    @Transactional
    public InjuryResponse updateInjury(Long id, InjuryRequest request) {
        ensureMatchExists(request.matchId());
        PlayerInjury injury = getInjuryRequired(id);
        fillInjury(injury, request);
        injuryMapper.updateById(injury);
        return toInjuryResponse(injury);
    }

    @Transactional
    public void deleteInjury(Long id) {
        injuryMapper.deleteById(getInjuryRequired(id).getId());
    }

    public PageResult<NewsResponse> news(Long page, Long pageSize, Long matchId, Long teamId, String keyword) {
        LambdaQueryWrapper<MatchNews> wrapper = new LambdaQueryWrapper<>();
        if (matchId != null) {
            wrapper.eq(MatchNews::getMatchId, matchId);
        }
        if (teamId != null) {
            wrapper.eq(MatchNews::getTeamId, teamId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(inner -> inner.like(MatchNews::getTitle, keyword)
                    .or()
                    .like(MatchNews::getSummary, keyword)
                    .or()
                    .like(MatchNews::getKeywords, keyword));
        }
        Page<MatchNews> result = newsMapper.selectPage(Page.of(normalizedPage(page), normalizedPageSize(pageSize)),
                wrapper.orderByDesc(MatchNews::getPublishedAt).orderByDesc(MatchNews::getCreatedAt));
        return PageResult.of(result.getRecords().stream().map(this::toNewsResponse).toList(),
                result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Transactional
    public NewsResponse createNews(NewsRequest request) {
        ensureMatchExists(request.matchId());
        MatchNews news = new MatchNews();
        fillNews(news, request);
        newsMapper.insert(news);
        return toNewsResponse(news);
    }

    @Transactional
    public NewsResponse updateNews(Long id, NewsRequest request) {
        ensureMatchExists(request.matchId());
        MatchNews news = getNewsRequired(id);
        fillNews(news, request);
        newsMapper.updateById(news);
        return toNewsResponse(news);
    }

    @Transactional
    public void deleteNews(Long id) {
        newsMapper.deleteById(getNewsRequired(id).getId());
    }

    public PageResult<HeadToHeadResponse> headToHead(Long page, Long pageSize, Long teamId, String keyword) {
        LambdaQueryWrapper<HeadToHeadRecord> wrapper = new LambdaQueryWrapper<>();
        if (teamId != null) {
            wrapper.and(inner -> inner.eq(HeadToHeadRecord::getHomeTeamId, teamId)
                    .or()
                    .eq(HeadToHeadRecord::getAwayTeamId, teamId));
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(inner -> inner.like(HeadToHeadRecord::getHomeTeam, keyword)
                    .or()
                    .like(HeadToHeadRecord::getAwayTeam, keyword)
                    .or()
                    .like(HeadToHeadRecord::getLeagueName, keyword));
        }
        Page<HeadToHeadRecord> result = headToHeadMapper.selectPage(Page.of(normalizedPage(page), normalizedPageSize(pageSize)),
                wrapper.orderByDesc(HeadToHeadRecord::getMatchTime));
        return PageResult.of(result.getRecords().stream().map(this::toHeadToHeadResponse).toList(),
                result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Transactional
    public HeadToHeadResponse createHeadToHead(HeadToHeadRequest request) {
        HeadToHeadRecord record = new HeadToHeadRecord();
        fillHeadToHead(record, request);
        headToHeadMapper.insert(record);
        return toHeadToHeadResponse(record);
    }

    @Transactional
    public HeadToHeadResponse updateHeadToHead(Long id, HeadToHeadRequest request) {
        HeadToHeadRecord record = getHeadToHeadRequired(id);
        fillHeadToHead(record, request);
        headToHeadMapper.updateById(record);
        return toHeadToHeadResponse(record);
    }

    @Transactional
    public void deleteHeadToHead(Long id) {
        headToHeadMapper.deleteById(getHeadToHeadRequired(id).getId());
    }

    public PageResult<RecentFormResponse> recentForms(Long page, Long pageSize, Long teamId, String keyword) {
        LambdaQueryWrapper<TeamRecentForm> wrapper = new LambdaQueryWrapper<>();
        if (teamId != null) {
            wrapper.eq(TeamRecentForm::getTeamId, teamId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(inner -> inner.like(TeamRecentForm::getTeamName, keyword)
                    .or()
                    .like(TeamRecentForm::getOpponentName, keyword)
                    .or()
                    .like(TeamRecentForm::getLeagueName, keyword));
        }
        Page<TeamRecentForm> result = recentFormMapper.selectPage(Page.of(normalizedPage(page), normalizedPageSize(pageSize)),
                wrapper.orderByDesc(TeamRecentForm::getMatchTime));
        return PageResult.of(result.getRecords().stream().map(this::toRecentFormResponse).toList(),
                result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Transactional
    public RecentFormResponse createRecentForm(RecentFormRequest request) {
        TeamRecentForm form = new TeamRecentForm();
        fillRecentForm(form, request);
        recentFormMapper.insert(form);
        return toRecentFormResponse(form);
    }

    @Transactional
    public RecentFormResponse updateRecentForm(Long id, RecentFormRequest request) {
        TeamRecentForm form = getRecentFormRequired(id);
        fillRecentForm(form, request);
        recentFormMapper.updateById(form);
        return toRecentFormResponse(form);
    }

    @Transactional
    public void deleteRecentForm(Long id) {
        recentFormMapper.deleteById(getRecentFormRequired(id).getId());
    }

    public MatchDataBundleResponse bundle(Long matchId) {
        MatchResponse match = footballMatchApplicationService.get(matchId);
        TeamResponse homeTeam = findTeam(match.homeTeamId(), match.homeTeam());
        TeamResponse awayTeam = findTeam(match.awayTeamId(), match.awayTeam());
        List<NewsResponse> news = newsMapper.selectList(new LambdaQueryWrapper<MatchNews>()
                        .eq(MatchNews::getMatchId, matchId)
                        .orderByDesc(MatchNews::getPublishedAt)
                        .orderByDesc(MatchNews::getCreatedAt)
                        .last("LIMIT 12"))
                .stream()
                .map(this::toNewsResponse)
                .toList();
        List<InjuryResponse> injuries = injuryMapper.selectList(new LambdaQueryWrapper<PlayerInjury>()
                        .eq(PlayerInjury::getMatchId, matchId)
                        .orderByDesc(PlayerInjury::getImpactLevel)
                        .orderByDesc(PlayerInjury::getUpdatedAt))
                .stream()
                .map(this::toInjuryResponse)
                .toList();
        List<HeadToHeadResponse> headToHead = headToHeadFor(match, homeTeam, awayTeam);
        List<RecentFormResponse> homeRecentForms = recentFormsFor(homeTeam, match.homeTeam());
        List<RecentFormResponse> awayRecentForms = recentFormsFor(awayTeam, match.awayTeam());
        return new MatchDataBundleResponse(homeTeam, awayTeam, news, injuries, headToHead, homeRecentForms, awayRecentForms);
    }

    private List<HeadToHeadResponse> headToHeadFor(MatchResponse match, TeamResponse homeTeam, TeamResponse awayTeam) {
        LambdaQueryWrapper<HeadToHeadRecord> wrapper = new LambdaQueryWrapper<>();
        if (homeTeam != null && awayTeam != null) {
            wrapper.and(inner -> inner.eq(HeadToHeadRecord::getHomeTeamId, homeTeam.id())
                    .eq(HeadToHeadRecord::getAwayTeamId, awayTeam.id()))
                    .or(inner -> inner.eq(HeadToHeadRecord::getHomeTeamId, awayTeam.id())
                            .eq(HeadToHeadRecord::getAwayTeamId, homeTeam.id()));
        } else {
            wrapper.and(inner -> inner.eq(HeadToHeadRecord::getHomeTeam, match.homeTeam())
                    .eq(HeadToHeadRecord::getAwayTeam, match.awayTeam()))
                    .or(inner -> inner.eq(HeadToHeadRecord::getHomeTeam, match.awayTeam())
                            .eq(HeadToHeadRecord::getAwayTeam, match.homeTeam()));
        }
        return headToHeadMapper.selectList(wrapper.orderByDesc(HeadToHeadRecord::getMatchTime).last("LIMIT 8"))
                .stream()
                .map(this::toHeadToHeadResponse)
                .toList();
    }

    private List<RecentFormResponse> recentFormsFor(TeamResponse team, String teamName) {
        LambdaQueryWrapper<TeamRecentForm> wrapper = new LambdaQueryWrapper<>();
        if (team != null) {
            wrapper.eq(TeamRecentForm::getTeamId, team.id());
        } else {
            wrapper.eq(TeamRecentForm::getTeamName, teamName);
        }
        return recentFormMapper.selectList(wrapper.orderByDesc(TeamRecentForm::getMatchTime).last("LIMIT 6"))
                .stream()
                .map(this::toRecentFormResponse)
                .toList();
    }

    private TeamResponse findTeam(Long teamId, String teamName) {
        FootballTeam team = null;
        if (teamId != null) {
            team = teamMapper.selectById(teamId);
        }
        if (team == null && StringUtils.hasText(teamName)) {
            team = teamMapper.selectOne(new LambdaQueryWrapper<FootballTeam>()
                    .eq(FootballTeam::getName, teamName)
                    .last("LIMIT 1"));
        }
        return team == null ? null : toTeamResponse(team);
    }

    private void fillLeague(FootballLeague league, LeagueRequest request) {
        league.setCountry(request.country());
        league.setName(request.name());
        league.setLevelName(request.levelName());
        league.setSeason(request.season());
        league.setLogoUrl(request.logoUrl());
        league.setStatus(request.status() == null ? ENABLED : request.status());
    }

    private void fillTeam(FootballTeam team, TeamRequest request) {
        team.setLeagueId(request.leagueId());
        team.setName(request.name());
        team.setShortName(request.shortName());
        team.setCountry(request.country());
        team.setCity(request.city());
        team.setLogoUrl(request.logoUrl());
        team.setRanking(request.ranking());
        team.setPoints(request.points());
        team.setFormText(request.formText());
        team.setStatus(request.status() == null ? ENABLED : request.status());
    }

    private void fillPlayer(FootballPlayer player, PlayerRequest request) {
        player.setTeamId(request.teamId());
        player.setName(request.name());
        player.setPosition(request.position());
        player.setShirtNumber(request.shirtNumber());
        player.setNationality(request.nationality());
        player.setStatus(StringUtils.hasText(request.status()) ? request.status() : "active");
    }

    private void fillInjury(PlayerInjury injury, InjuryRequest request) {
        injury.setMatchId(request.matchId());
        injury.setTeamId(request.teamId());
        injury.setPlayerId(request.playerId());
        injury.setPlayerName(request.playerName());
        injury.setReason(request.reason());
        injury.setImpactLevel(request.impactLevel());
        injury.setExpectedReturnAt(request.expectedReturnAt());
        injury.setStatus(StringUtils.hasText(request.status()) ? request.status() : "out");
        injury.setSource(request.source());
    }

    private void fillNews(MatchNews news, NewsRequest request) {
        news.setMatchId(request.matchId());
        news.setTeamId(request.teamId());
        news.setTitle(request.title());
        news.setUrl(request.url());
        news.setSource(request.source());
        news.setSummary(request.summary());
        news.setSentiment(request.sentiment());
        news.setImpactLevel(request.impactLevel());
        news.setKeywords(request.keywords());
        news.setPublishedAt(request.publishedAt());
    }

    private void fillHeadToHead(HeadToHeadRecord record, HeadToHeadRequest request) {
        record.setHomeTeamId(request.homeTeamId());
        record.setAwayTeamId(request.awayTeamId());
        record.setHomeTeam(request.homeTeam());
        record.setAwayTeam(request.awayTeam());
        record.setLeagueName(request.leagueName());
        record.setMatchTime(request.matchTime());
        record.setHomeScore(request.homeScore());
        record.setAwayScore(request.awayScore());
        record.setResult(request.result());
    }

    private void fillRecentForm(TeamRecentForm form, RecentFormRequest request) {
        form.setTeamId(request.teamId());
        form.setTeamName(request.teamName());
        form.setLeagueName(request.leagueName());
        form.setMatchTime(request.matchTime());
        form.setOpponentName(request.opponentName());
        form.setHomeAway(request.homeAway());
        form.setGoalsFor(request.goalsFor());
        form.setGoalsAgainst(request.goalsAgainst());
        form.setResult(request.result());
    }

    private LeagueResponse toLeagueResponse(FootballLeague league) {
        return new LeagueResponse(league.getId(), league.getCountry(), league.getName(), league.getLevelName(),
                league.getSeason(), league.getLogoUrl(), league.getStatus(), league.getCreatedAt(), league.getUpdatedAt());
    }

    private TeamResponse toTeamResponse(FootballTeam team) {
        FootballLeague league = team.getLeagueId() == null ? null : leagueMapper.selectById(team.getLeagueId());
        return new TeamResponse(team.getId(), team.getLeagueId(), league == null ? null : league.getName(),
                team.getName(), team.getShortName(), team.getCountry(), team.getCity(), team.getLogoUrl(),
                team.getRanking(), team.getPoints(), team.getFormText(), team.getStatus(),
                team.getCreatedAt(), team.getUpdatedAt());
    }

    private PlayerResponse toPlayerResponse(FootballPlayer player) {
        FootballTeam team = teamMapper.selectById(player.getTeamId());
        return new PlayerResponse(player.getId(), player.getTeamId(), team == null ? null : team.getName(),
                player.getName(), player.getPosition(), player.getShirtNumber(), player.getNationality(), player.getStatus(),
                player.getCreatedAt(), player.getUpdatedAt());
    }

    private InjuryResponse toInjuryResponse(PlayerInjury injury) {
        FootballTeam team = injury.getTeamId() == null ? null : teamMapper.selectById(injury.getTeamId());
        return new InjuryResponse(injury.getId(), injury.getMatchId(), injury.getTeamId(), team == null ? null : team.getName(),
                injury.getPlayerId(), injury.getPlayerName(), injury.getReason(), injury.getImpactLevel(),
                injury.getExpectedReturnAt(), injury.getStatus(), injury.getSource(), injury.getCreatedAt(), injury.getUpdatedAt());
    }

    private NewsResponse toNewsResponse(MatchNews news) {
        FootballTeam team = news.getTeamId() == null ? null : teamMapper.selectById(news.getTeamId());
        return new NewsResponse(news.getId(), news.getMatchId(), news.getTeamId(), team == null ? null : team.getName(),
                news.getTitle(), news.getUrl(), news.getSource(), news.getSummary(), news.getSentiment(),
                news.getImpactLevel(), news.getKeywords(), news.getPublishedAt(), news.getCreatedAt(), news.getUpdatedAt());
    }

    private HeadToHeadResponse toHeadToHeadResponse(HeadToHeadRecord record) {
        return new HeadToHeadResponse(record.getId(), record.getHomeTeamId(), record.getAwayTeamId(),
                record.getHomeTeam(), record.getAwayTeam(), record.getLeagueName(), record.getMatchTime(),
                record.getHomeScore(), record.getAwayScore(), record.getResult(), record.getCreatedAt(), record.getUpdatedAt());
    }

    private RecentFormResponse toRecentFormResponse(TeamRecentForm form) {
        return new RecentFormResponse(form.getId(), form.getTeamId(), form.getTeamName(), form.getLeagueName(),
                form.getMatchTime(), form.getOpponentName(), form.getHomeAway(), form.getGoalsFor(),
                form.getGoalsAgainst(), form.getResult(), form.getCreatedAt(), form.getUpdatedAt());
    }

    private FootballLeague getLeagueRequired(Long id) {
        FootballLeague league = leagueMapper.selectById(id);
        if (league == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "赛事不存在");
        }
        return league;
    }

    private FootballTeam getTeamRequired(Long id) {
        FootballTeam team = teamMapper.selectById(id);
        if (team == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "球队不存在");
        }
        return team;
    }

    private FootballPlayer getPlayerRequired(Long id) {
        FootballPlayer player = playerMapper.selectById(id);
        if (player == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "球员不存在");
        }
        return player;
    }

    private PlayerInjury getInjuryRequired(Long id) {
        PlayerInjury injury = injuryMapper.selectById(id);
        if (injury == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "伤停记录不存在");
        }
        return injury;
    }

    private MatchNews getNewsRequired(Long id) {
        MatchNews news = newsMapper.selectById(id);
        if (news == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "新闻不存在");
        }
        return news;
    }

    private HeadToHeadRecord getHeadToHeadRequired(Long id) {
        HeadToHeadRecord record = headToHeadMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "历史交锋不存在");
        }
        return record;
    }

    private TeamRecentForm getRecentFormRequired(Long id) {
        TeamRecentForm form = recentFormMapper.selectById(id);
        if (form == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "近期战绩不存在");
        }
        return form;
    }

    private void ensureMatchExists(Long matchId) {
        if (!footballMatchApplicationService.exists(matchId)) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "比赛不存在");
        }
    }

    private long normalizedPage(Long page) {
        return page == null || page < 1 ? 1 : page;
    }

    private long normalizedPageSize(Long pageSize) {
        if (pageSize == null || pageSize < 1) {
            return 20;
        }
        return Math.min(pageSize, 100);
    }
}
