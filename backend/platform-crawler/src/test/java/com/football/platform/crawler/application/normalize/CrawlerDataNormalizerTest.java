package com.football.platform.crawler.application.normalize;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CrawlerDataNormalizerTest {

    private final CrawlerDataNormalizer normalizer = new CrawlerDataNormalizer();

    @Test
    void normalizeTeamNameRemovesClubSuffix() {
        assertEquals("Manchester United", normalizer.normalizeTeamName("Manchester United FC"));
        assertEquals("Tottenham", normalizer.normalizeTeamName("Tottenham Hotspur 俱乐部"));
        assertEquals("Chelsea", normalizer.normalizeTeamName("  Chelsea  CF "));
    }

    @Test
    void normalizeTeamNameKeepsPlainNames() {
        assertEquals("Arsenal", normalizer.normalizeTeamName("Arsenal"));
    }

    @Test
    void teamKeyLowercasesAndTrims() {
        assertEquals("manchester united", normalizer.teamKey("Manchester United FC"));
    }

    @Test
    void normalizeLeagueNameMapsAliases() {
        assertEquals("Premier League", normalizer.normalizeLeagueName("英格兰超级联赛"));
        assertEquals("La Liga", normalizer.normalizeLeagueName("laliga"));
        assertEquals("UEFA Champions League", normalizer.normalizeLeagueName("UCL"));
    }

    @Test
    void normalizeSourcePrefersNonEmpty() {
        assertEquals("oddsapi", normalizer.normalizeSource("oddsapi", "fallback"));
        assertEquals("fallback", normalizer.normalizeSource("", "fallback"));
        assertEquals("fallback", normalizer.normalizeSource(null, "fallback"));
    }

    @Test
    void parseMatchTimeAcceptsMultipleFormats() {
        assertTrue(normalizer.parseMatchTime("2024-05-01 18:30") != null);
        assertTrue(normalizer.parseMatchTime("2024-05-01T18:30:00") != null);
        assertTrue(normalizer.parseMatchTime("2024/05/01 18:30") != null);
        assertEquals(null, normalizer.parseMatchTime("not-a-date"));
    }

    @Test
    void classifySentimentRecognizesKeywords() {
        assertEquals("positive", normalizer.classifySentiment("球队连胜，晋级决赛"));
        assertEquals("negative", normalizer.classifySentiment("主力伤停，红牌停赛"));
        assertEquals("neutral", normalizer.classifySentiment("今日训练"));
    }
}
