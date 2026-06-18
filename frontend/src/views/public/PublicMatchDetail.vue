<template>
  <main class="public-shell">
    <header class="public-top">
      <RouterLink class="public-brand" to="/">
        <ArrowLeft :size="20" />
        <strong>返回比赛列表</strong>
      </RouterLink>
      <RouterLink class="admin-link" to="/admin">管理后台</RouterLink>
    </header>

    <section v-if="match" class="detail-head">
      <div>
        <p class="page-kicker">{{ match.leagueName }}</p>
        <h1>{{ match.homeTeam }} <span>vs</span> {{ match.awayTeam }}</h1>
        <p class="detail-time">{{ match.matchTime }} · {{ statusLabel(match.status) }}</p>
        <div class="hero-tags">
          <span v-if="match.latestOdds?.homeWin" class="tag tag-pitch">主胜 {{ match.latestOdds.homeWin }}</span>
          <span v-if="match.latestOdds?.draw" class="tag tag-soft">平 {{ match.latestOdds.draw }}</span>
          <span v-if="match.latestOdds?.awayWin" class="tag tag-warn">客胜 {{ match.latestOdds.awayWin }}</span>
          <span v-if="match.latestOdds?.source" class="tag tag-muted">来源 {{ match.latestOdds.source }}</span>
        </div>
      </div>
      <div class="score-card">
        <span>当前比分</span>
        <strong>{{ match.homeScore ?? '-' }} : {{ match.awayScore ?? '-' }}</strong>
        <small v-if="match.latestOdds?.collectTime">最近赔率更新 {{ match.latestOdds.collectTime }}</small>
        <el-button
          v-if="userStore.isAuthenticated"
          :type="favorited ? 'danger' : 'primary'"
          :icon="favorited ? HeartOff : Heart"
          class="favorite-btn"
          size="small"
          @click="toggleFavorite"
        >
          {{ favorited ? '取消收藏' : '收藏比赛' }}
        </el-button>
        <RouterLink v-else class="favorite-login" to="/auth">登录后可收藏</RouterLink>
      </div>
    </section>

    <section v-if="match" class="nav-tabs">
      <a v-for="tab in tabs" :key="tab.id" :href="`#${tab.id}`">{{ tab.label }}</a>
    </section>

    <section v-if="match" class="detail-grid">
      <div :id="tabs[0].id" class="modern-panel detail-panel">
        <div class="section-title">
          <h2>赔率走势</h2>
          <div class="filter-row">
            <el-segmented v-model="oddsRange" :options="rangeOptions" size="small" @change="renderCharts" />
          </div>
        </div>
        <div class="charts-grid">
          <div class="chart-card">
            <h3>胜平负</h3>
            <div ref="winChartRef" class="odds-chart"></div>
          </div>
          <div class="chart-card">
            <h3>让球</h3>
            <div ref="handicapChartRef" class="odds-chart"></div>
          </div>
          <div class="chart-card">
            <h3>大小球</h3>
            <div ref="overUnderChartRef" class="odds-chart"></div>
          </div>
        </div>
      </div>

      <div :id="tabs[1].id" class="modern-panel detail-panel">
        <div class="section-title">
          <h2>球队资料</h2>
          <span class="status-pill">Team Context</span>
        </div>
        <div class="team-profile-grid">
          <div v-for="team in [match.dataBundle?.homeTeam, match.dataBundle?.awayTeam]" :key="team?.id || team?.name" class="team-profile">
            <span>{{ team?.leagueName || match.leagueName }}</span>
            <strong>{{ team?.name || '-' }}</strong>
            <small>{{ team?.country || '-' }} · 排名 {{ team?.ranking ?? '-' }} · 积分 {{ team?.points ?? '-' }}</small>
            <em>{{ team?.formText || '暂无近期走势摘要' }}</em>
          </div>
        </div>
      </div>

      <div :id="tabs[2].id" class="intel-grid">
        <div class="modern-panel detail-panel">
          <div class="section-title">
            <h2>新闻动态</h2>
            <span :class="['status-pill', match.dataBundle?.news?.length ? '' : 'is-off']">{{ match.dataBundle?.news?.length || 0 }}</span>
          </div>
          <div v-if="match.dataBundle?.news?.length" class="news-list">
            <article v-for="item in match.dataBundle.news" :key="item.id" class="news-item">
              <div>
                <strong>{{ item.title }}</strong>
                <span>{{ item.source || '未知来源' }} · {{ item.publishedAt || '-' }}</span>
              </div>
              <p>{{ item.summary || '暂无摘要' }}</p>
              <footer>
                <small>{{ item.teamName || '全场' }}</small>
                <small>{{ sentimentLabel(item.sentiment) }} / {{ impactLabel(item.impactLevel) }}</small>
              </footer>
            </article>
          </div>
          <el-empty v-else description="暂无新闻" />
        </div>

        <div class="modern-panel detail-panel">
          <div class="section-title">
            <h2>伤停信息</h2>
            <span :class="['status-pill', match.dataBundle?.injuries?.length ? 'is-risk' : '']">{{ match.dataBundle?.injuries?.length || 0 }}</span>
          </div>
          <div v-if="match.dataBundle?.injuries?.length" class="injury-list">
            <div v-for="item in match.dataBundle.injuries" :key="item.id" class="injury-item">
              <strong>{{ item.playerName }}</strong>
              <span>{{ item.teamName || '-' }} · {{ injuryStatusLabel(item.status) }}</span>
              <p>{{ item.reason || '未填写原因' }}</p>
              <small>{{ impactLabel(item.impactLevel) }} · {{ item.source || 'manual' }}</small>
            </div>
          </div>
          <el-empty v-else description="暂无伤停" />
        </div>
      </div>

      <div :id="tabs[3].id" class="intel-grid">
        <div class="modern-panel detail-panel">
          <div class="section-title">
            <h2>历史交锋</h2>
            <span class="status-pill">{{ match.dataBundle?.headToHead?.length || 0 }} 场</span>
          </div>
          <div v-if="match.dataBundle?.headToHead?.length" class="compact-table">
            <div v-for="item in match.dataBundle.headToHead" :key="item.id">
              <span>{{ item.matchTime }}</span>
              <strong>{{ item.homeTeam }} {{ item.homeScore ?? '-' }} : {{ item.awayScore ?? '-' }} {{ item.awayTeam }}</strong>
              <small>{{ item.leagueName || '-' }}</small>
            </div>
          </div>
          <el-empty v-else description="暂无交锋记录" />
        </div>

        <div class="modern-panel detail-panel">
          <div class="section-title">
            <h2>近期战绩</h2>
            <span class="status-pill">Form</span>
          </div>
          <div class="form-columns">
            <div v-for="group in recentGroups" :key="group.title" class="compact-table">
              <h3>{{ group.title }}</h3>
              <div v-for="item in group.items" :key="item.id">
                <span>{{ item.matchTime }}</span>
                <strong>{{ resultLabel(item.result) }} {{ item.goalsFor ?? '-' }} : {{ item.goalsAgainst ?? '-' }} vs {{ item.opponentName }}</strong>
                <small>{{ item.homeAway === 'home' ? '主场' : '客场' }} · {{ item.leagueName || '-' }}</small>
              </div>
              <el-empty v-if="!group.items.length" description="暂无记录" />
            </div>
          </div>
        </div>
      </div>

      <div :id="tabs[4].id" class="modern-panel detail-panel">
        <div class="section-title">
          <h2>AI 分析报告</h2>
          <span :class="['status-pill', report ? '' : 'is-off']">{{ report ? 'Published' : 'Empty' }}</span>
        </div>
        <div v-if="report" class="report-wrap">
          <div class="metric-row">
            <div class="metric"><span>主胜概率</span><strong>{{ report.homeWinProbability ?? '-' }}%</strong></div>
            <div class="metric"><span>平局概率</span><strong>{{ report.drawProbability ?? '-' }}%</strong></div>
            <div class="metric"><span>客胜概率</span><strong>{{ report.awayWinProbability ?? '-' }}%</strong></div>
            <div class="metric"><span>信心指数</span><strong>{{ report.confidenceScore ?? '-' }}</strong></div>
            <div class="metric"><span>风险等级</span><strong>{{ report.riskLevel || '-' }}</strong></div>
            <div class="metric"><span>推荐方向</span><strong>{{ report.recommendation || directionLabel(report.predictionDirection) }}</strong></div>
          </div>
          <div v-if="report.keyFactors?.length" class="factor-card">
            <h3>关键依据</h3>
            <ul>
              <li v-for="(item, index) in report.keyFactors" :key="index">{{ item }}</li>
            </ul>
          </div>
          <article class="report-content">{{ report.reportContent }}</article>
        </div>
        <el-empty v-else description="暂无已发布报告" />
      </div>
    </section>
  </main>
</template>

<script setup lang="ts">
import * as echarts from 'echarts'
import { computed, nextTick, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft, Heart, HeartOff } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { api } from '../../utils/api'
import { ensureEcharts } from '../../utils/echarts'
import { useUserStore } from '../../stores/user'
import type { MatchItem, MatchOdds, Report } from '../../types'

const userStore = useUserStore()

const route = useRoute()
const match = ref<MatchItem | null>(null)
const report = ref<Report | null>(null)
const odds = ref<MatchOdds[]>([])
const winChartRef = ref<HTMLDivElement | null>(null)
const handicapChartRef = ref<HTMLDivElement | null>(null)
const overUnderChartRef = ref<HTMLDivElement | null>(null)
const oddsRange = ref<'all' | '24h' | '7d'>('all')
const charts: echarts.ECharts[] = []
const favorited = ref(false)

async function toggleFavorite() {
  if (!match.value || !userStore.isAuthenticated) return
  try {
    if (favorited.value) {
      await api.delete('/api/favorites', { data: { matchId: match.value.id } })
      favorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await api.post('/api/favorites', { matchId: match.value.id })
      favorited.value = true
      ElMessage.success('已收藏')
    }
  } catch {
    ElMessage.error('操作失败，请稍后再试')
  }
}

const rangeOptions = [
  { label: '全部', value: 'all' },
  { label: '近 24 小时', value: '24h' },
  { label: '近 7 天', value: '7d' }
]

const tabs = [
  { id: 'section-odds', label: '赔率走势' },
  { id: 'section-team', label: '球队资料' },
  { id: 'section-news', label: '情报' },
  { id: 'section-history', label: '历史' },
  { id: 'section-report', label: '分析报告' }
]

const recentGroups = computed(() => [
  { title: match.value?.homeTeam || '主队', items: match.value?.dataBundle?.homeRecentForms || [] },
  { title: match.value?.awayTeam || '客队', items: match.value?.dataBundle?.awayRecentForms || [] }
])

onMounted(async () => {
  ensureEcharts()
  await load()
})

async function load() {
  const id = route.params.id
  match.value = await api.get<MatchItem>(`/api/matches/${id}`)
  odds.value = await api.get<MatchOdds[]>(`/api/matches/${id}/odds/history`)
  try {
    report.value = await api.get<Report>(`/api/matches/${id}/report`)
  } catch {
    report.value = null
  }
  if (userStore.isAuthenticated && match.value) {
    try {
      const list = await api.get<{ matchId: number }[]>('/api/favorites')
      favorited.value = list.some((item) => item.matchId === match.value!.id)
    } catch {
      favorited.value = false
    }
  }
  await nextTick()
  renderCharts()
}

function filteredOdds(type: string) {
  let list = odds.value.filter((item) => item.oddsType === type)
  if (oddsRange.value !== 'all') {
    const cutoff = new Date()
    if (oddsRange.value === '24h') {
      cutoff.setHours(cutoff.getHours() - 24)
    } else {
      cutoff.setDate(cutoff.getDate() - 7)
    }
    list = list.filter((item) => item.collectTime && new Date(item.collectTime).getTime() >= cutoff.getTime())
  }
  return list
}

function renderCharts() {
  disposeCharts()
  renderChart(winChartRef.value, filteredOdds('win_draw_win'), {
    home: (item: MatchOdds) => item.homeWin,
    draw: (item: MatchOdds) => item.draw,
    away: (item: MatchOdds) => item.awayWin,
    colors: ['#115b3a', '#b76b16', '#b42318'],
    legends: ['主胜', '平局', '客胜']
  })
  renderChart(handicapChartRef.value, filteredOdds('handicap'), {
    home: (item: MatchOdds) => item.homeLine,
    draw: (item: MatchOdds) => null,
    away: (item: MatchOdds) => item.awayLine,
    colors: ['#345995', '#5f6f52'],
    legends: ['主队线', '客队线']
  })
  renderChart(overUnderChartRef.value, filteredOdds('over_under'), {
    home: (item: MatchOdds) => item.overOdds,
    draw: (item: MatchOdds) => null,
    away: (item: MatchOdds) => item.underOdds,
    colors: ['#7b4f83', '#b9850b'],
    legends: ['大球', '小球']
  })
}

function renderChart(dom: HTMLDivElement | null, rows: MatchOdds[], config: { home: (i: MatchOdds) => number | null; draw: (i: MatchOdds) => number | null; away: (i: MatchOdds) => number | null; colors: string[]; legends: string[] }) {
  if (!dom) return
  if (rows.length === 0) {
    dom.innerHTML = '<div class="empty-chart">暂无盘口数据</div>'
    return
  }
  const chart = echarts.init(dom)
  charts.push(chart)
  const times = rows.map((item) => item.collectTime)
  const series = []
  const accessors = [config.home, config.draw, config.away]
  const colors = config.colors
  const legends = config.legends
  accessors.forEach((accessor, index) => {
    if (accessor == null) return
    series.push({
      name: legends[index],
      type: 'line',
      smooth: true,
      symbolSize: 6,
      lineStyle: { width: 2 },
      itemStyle: { color: colors[index] },
      data: rows.map((row) => accessor(row) ?? null)
    })
  })
  chart.setOption({
    color: colors,
    tooltip: { trigger: 'axis' },
    legend: { top: 0 },
    grid: { left: 36, right: 18, top: 36, bottom: 32 },
    xAxis: { type: 'category', data: times, axisLabel: { hideOverlap: true } },
    yAxis: { type: 'value', scale: true },
    dataZoom: [{ type: 'inside' }, { type: 'slider', height: 16, bottom: 4 }],
    series
  })
}

function disposeCharts() {
  while (charts.length) {
    const chart = charts.pop()
    chart?.dispose()
  }
  if (winChartRef.value) winChartRef.value.innerHTML = ''
  if (handicapChartRef.value) handicapChartRef.value.innerHTML = ''
  if (overUnderChartRef.value) overUnderChartRef.value.innerHTML = ''
}

function statusLabel(status: string) {
  const labels: Record<string, string> = {
    scheduled: '未开始',
    live: '进行中',
    finished: '已结束',
    cancelled: '取消'
  }
  return labels[status] || status
}

function sentimentLabel(value?: string) {
  const labels: Record<string, string> = { positive: '正面', neutral: '中性', negative: '负面' }
  return labels[value || ''] || '未标注'
}

function impactLabel(value?: string) {
  const labels: Record<string, string> = { high: '高影响', medium: '中影响', low: '低影响' }
  return labels[value || ''] || '未标注'
}

function injuryStatusLabel(value?: string) {
  const labels: Record<string, string> = { out: '缺阵', doubtful: '出战成疑', suspended: '停赛' }
  return labels[value || ''] || value || '-'
}

function resultLabel(value?: string) {
  const labels: Record<string, string> = { W: '胜', D: '平', L: '负' }
  return labels[value || ''] || value || '-'
}

function directionLabel(value?: string) {
  const labels: Record<string, string> = { home_win: '主胜', draw: '平局', away_win: '客胜' }
  return labels[value || ''] || '-'
}
</script>

<style scoped>
.public-shell {
  min-height: 100vh;
  padding: 22px clamp(16px, 4vw, 54px) 54px;
  background:
    linear-gradient(90deg, rgba(17, 91, 58, 0.05) 1px, transparent 1px),
    linear-gradient(0deg, rgba(17, 91, 58, 0.05) 1px, transparent 1px),
    #eef1e8;
  background-size: 34px 34px;
}

.public-top,
.detail-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
}

.public-brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.admin-link {
  padding: 9px 13px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.86);
  box-shadow: var(--shadow-soft);
}

.detail-head {
  align-items: end;
  margin: 38px 0 18px;
  flex-wrap: wrap;
}

.detail-head h1 {
  max-width: 980px;
  margin: 0;
  font-size: clamp(38px, 7vw, 86px);
  line-height: 0.95;
  letter-spacing: 0;
}

.detail-head h1 span {
  color: var(--muted);
  font-size: 0.42em;
}

.detail-time {
  margin: 16px 0 0;
  color: var(--muted);
}

.hero-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
}

.tag {
  padding: 6px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 800;
}

.tag-pitch {
  background: rgba(17, 91, 58, 0.18);
  color: var(--pitch);
}

.tag-soft {
  background: rgba(191, 215, 93, 0.32);
  color: #4d5a18;
}

.tag-warn {
  background: rgba(244, 191, 79, 0.32);
  color: #8b5d0b;
}

.tag-muted {
  background: rgba(0, 0, 0, 0.06);
  color: var(--muted);
}

.score-card {
  min-width: 200px;
  padding: 18px;
  border-radius: 8px;
  background: #101914;
  color: #fff;
  box-shadow: var(--shadow);
}

.score-card span,
.score-card strong,
.score-card small {
  display: block;
}

.score-card span {
  color: #a9b8af;
  font-size: 12px;
}

.score-card strong {
  margin-top: 8px;
  font-size: 42px;
  line-height: 1;
}

.score-card small {
  margin-top: 6px;
  color: #a9b8af;
  font-size: 12px;
}

.favorite-btn {
  margin-top: 12px;
  width: 100%;
}

.favorite-login {
  display: inline-block;
  margin-top: 12px;
  padding: 6px 10px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.18);
  color: #cfe86a;
  font-size: 12px;
  font-weight: 700;
  text-align: center;
}

.nav-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.nav-tabs a {
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.78);
  border: 1px solid var(--line);
  color: var(--ink);
  font-weight: 700;
  text-decoration: none;
  transition: background 180ms ease;
}

.nav-tabs a:hover {
  background: rgba(17, 91, 58, 0.16);
}

.detail-grid {
  display: grid;
  gap: 16px;
}

.intel-grid,
.team-profile-grid,
.form-columns {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.detail-panel {
  padding: 18px;
}

.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-top: 16px;
}

.chart-card {
  padding: 12px;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  background: rgba(255, 255, 255, 0.62);
}

.chart-card h3 {
  margin: 0 0 8px;
  font-size: 13px;
  color: var(--muted);
}

.odds-chart {
  width: 100%;
  height: 220px;
}

.empty-chart {
  height: 100%;
  display: grid;
  place-items: center;
  color: var(--muted);
  font-size: 12px;
}

.report-wrap {
  display: grid;
  gap: 18px;
}

.factor-card {
  padding: 12px 16px;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  background: var(--panel-soft);
}

.factor-card h3 {
  margin: 0 0 8px;
  font-size: 14px;
  color: var(--ink-soft);
}

.factor-card ul {
  margin: 0;
  padding-left: 18px;
  color: var(--ink);
}

.factor-card li {
  padding: 4px 0;
}

.team-profile {
  display: grid;
  gap: 8px;
  padding: 16px;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  background: var(--panel-soft);
}

.team-profile span,
.team-profile small,
.team-profile em,
.news-item span,
.news-item small,
.injury-item span,
.injury-item small,
.compact-table span,
.compact-table small {
  color: var(--muted);
  font-style: normal;
  font-size: 12px;
}

.team-profile strong {
  font-size: 24px;
}

.news-list,
.injury-list,
.compact-table {
  display: grid;
  gap: 10px;
}

.news-item,
.injury-item,
.compact-table > div {
  display: grid;
  gap: 7px;
  padding: 13px;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  background: rgba(255, 255, 255, 0.72);
}

.news-item p,
.injury-item p {
  margin: 0;
  color: #2d3a33;
  line-height: 1.62;
}

.news-item footer {
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

.compact-table h3 {
  margin: 0;
  font-size: 15px;
}

@media (max-width: 980px) {
  .charts-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 820px) {
  .public-top,
  .detail-head {
    align-items: stretch;
    flex-direction: column;
  }

  .intel-grid,
  .team-profile-grid,
  .form-columns {
    grid-template-columns: 1fr;
  }
}
</style>
