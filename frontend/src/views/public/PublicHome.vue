<template>
  <main class="public-shell">
    <header class="public-top">
      <RouterLink class="public-brand" to="/">
        <span class="brand-icon"><Trophy :size="22" /></span>
        <strong>足彩 AI 分析</strong>
      </RouterLink>
      <nav class="public-nav">
        <RouterLink v-if="userStore.isAuthenticated" class="user-link" to="/me">
          {{ userStore.profile?.nickname || userStore.profile?.username || '个人中心' }}
        </RouterLink>
        <RouterLink v-else class="user-link" to="/auth">登录 / 注册</RouterLink>
        <RouterLink class="admin-link" to="/admin">管理后台</RouterLink>
      </nav>
    </header>

    <section class="public-hero">
      <div class="hero-copy">
        <p class="page-kicker">Match Intelligence</p>
        <h1>赛前数据与 AI 风险提示</h1>
        <p class="hero-subtitle">聚合比赛信息、赔率变化和已发布分析报告，只提供概率评估与理性参考。</p>
      </div>
      <div class="hero-card">
        <span>今日筛选</span>
        <strong>{{ page.total }}</strong>
        <small>场比赛进入分析池</small>
        <div class="risk-note">赛事结果具有不确定性，平台分析仅基于公开数据和模型推演，不构成投注建议，请理性参考。</div>
      </div>
    </section>

    <section class="accuracy-strip" v-if="accuracy">
      <div>
        <span>历史命中率（仅展示已落库报告）</span>
        <strong>{{ formatRate(accuracy.winDrawWinHitRate) }}%</strong>
        <small>样本 {{ accuracy.totalReports }} · 已评估 {{ accuracy.evaluatedReports }}</small>
      </div>
      <div>
        <span>任一命中</span>
        <strong>{{ formatRate(accuracy.anyHitRate) }}%</strong>
        <small>含胜平负或比分命中</small>
      </div>
      <div>
        <span>比分命中</span>
        <strong>{{ formatRate(accuracy.scoreHitRate) }}%</strong>
        <small>仅作样本量参考，不代表收益</small>
      </div>
      <div>
        <span>平均信心</span>
        <strong>{{ accuracy.averageConfidence ?? 0 }}</strong>
        <small>已发布报告的信心指数均值</small>
      </div>
    </section>

    <section class="toolbar public-filter">
      <el-date-picker v-model="query.date" type="date" value-format="YYYY-MM-DD" placeholder="比赛日期" />
      <el-input v-model="query.leagueName" placeholder="赛事名称" clearable style="width: 160px" />
      <el-select v-model="query.riskLevel" placeholder="风险等级" clearable style="width: 130px">
        <el-option label="高风险" value="高" />
        <el-option label="中风险" value="中" />
        <el-option label="低风险" value="低" />
      </el-select>
      <el-select v-model="query.minConfidence" placeholder="最低信心" clearable style="width: 130px">
        <el-option :value="75" label="≥ 75 高信心" />
        <el-option :value="60" label="≥ 60 中信心" />
      </el-select>
      <el-button :type="query.popular ? 'success' : 'default'" :icon="Flame" @click="togglePopular">热门推荐</el-button>
      <el-button type="primary" :icon="Search" @click="load">筛选比赛</el-button>
    </section>

    <section class="match-grid" v-loading="loading">
      <RouterLink v-for="match in page.items" :key="match.id" class="match-card" :to="`/matches/${match.id}`">
        <div class="match-card__top">
          <span>{{ match.leagueName }}</span>
          <b>{{ statusLabel(match.status) }}</b>
        </div>
        <div class="teams">
          <strong>{{ match.homeTeam }}</strong>
          <em>vs</em>
          <strong>{{ match.awayTeam }}</strong>
        </div>
        <div class="match-time">
          <CalendarDays :size="15" />
          {{ match.matchTime }}
        </div>
        <div class="odds-strip">
          <span><small>主胜</small>{{ match.latestOdds?.homeWin ?? '-' }}</span>
          <span><small>平</small>{{ match.latestOdds?.draw ?? '-' }}</span>
          <span><small>客胜</small>{{ match.latestOdds?.awayWin ?? '-' }}</span>
        </div>
        <div v-if="match.confidenceScore || match.riskLevel" class="confidence-strip">
          <span v-if="match.confidenceScore" class="badge badge-confidence">信心 {{ match.confidenceScore }}</span>
          <span v-if="match.riskLevel" class="badge" :class="`badge-risk-${riskTone(match.riskLevel)}`">{{ match.riskLevel }}</span>
        </div>
      </RouterLink>
      <el-empty v-if="!loading && page.items.length === 0" description="暂无比赛数据" />
    </section>
  </main>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { CalendarDays, Flame, Search, Trophy } from 'lucide-vue-next'
import { api, type PageResult } from '../../utils/api'
import { useUserStore } from '../../stores/user'
import type { AccuracyOverview, MatchItem } from '../../types'

const userStore = useUserStore()
const loading = ref(false)
const query = reactive({
  page: 1,
  pageSize: 24,
  date: '',
  leagueName: '',
  status: '',
  riskLevel: '' as string,
  minConfidence: undefined as number | undefined,
  popular: false
})
const page = reactive<PageResult<MatchItem>>({ items: [], page: 1, pageSize: 24, total: 0 })
const accuracy = ref<AccuracyOverview | null>(null)

onMounted(async () => {
  await Promise.all([load(), loadAccuracy()])
})

async function load() {
  loading.value = true
  try {
    const data = await api.get<PageResult<MatchItem>>('/api/matches', { params: query })
    Object.assign(page, data)
  } finally {
    loading.value = false
  }
}

function togglePopular() {
  query.popular = !query.popular
  load()
}

function riskTone(risk?: string) {
  if (!risk) return 'unknown'
  if (risk.includes('高')) return 'high'
  if (risk.includes('中')) return 'medium'
  if (risk.includes('低')) return 'low'
  return 'unknown'
}

async function loadAccuracy() {
  try {
    accuracy.value = await api.get<AccuracyOverview>('/api/accuracy/overview')
  } catch {
    accuracy.value = null
  }
}

function formatRate(value?: number) {
  if (value === null || value === undefined) return '-'
  return (value * 100).toFixed(2)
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
</script>

<style scoped>
.public-shell {
  min-height: 100vh;
  padding: 22px clamp(16px, 4vw, 54px) 54px;
  background:
    linear-gradient(90deg, rgba(17, 91, 58, 0.05) 1px, transparent 1px),
    linear-gradient(0deg, rgba(17, 91, 58, 0.05) 1px, transparent 1px),
    radial-gradient(circle at 84% 14%, rgba(191, 215, 93, 0.26), transparent 24%),
    #eef1e8;
  background-size: 34px 34px, 34px 34px, auto, auto;
}

.public-top,
.public-hero {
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

.brand-icon {
  width: 38px;
  height: 38px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  background: #101914;
  color: #cfe86a;
}

.admin-link {
  padding: 9px 13px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.86);
  box-shadow: var(--shadow-soft);
}

.public-nav {
  display: flex;
  gap: 12px;
  align-items: center;
}

.user-link {
  padding: 9px 13px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.86);
  box-shadow: var(--shadow-soft);
  color: var(--pitch);
  font-weight: 700;
}

.public-hero {
  align-items: stretch;
  margin: 38px 0 18px;
}

.hero-copy {
  max-width: 820px;
}

.hero-copy h1 {
  margin: 0;
  max-width: 820px;
  font-size: clamp(44px, 8vw, 92px);
  line-height: 0.92;
  letter-spacing: 0;
}

.hero-subtitle {
  max-width: 660px;
  margin: 18px 0 0;
  color: var(--muted);
  font-size: 17px;
  line-height: 1.7;
}

.hero-card {
  width: min(360px, 100%);
  padding: 18px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: var(--shadow);
}

.hero-card span,
.hero-card small,
.hero-card strong {
  display: block;
}

.hero-card span {
  color: var(--muted);
  font-size: 12px;
  font-weight: 800;
}

.hero-card strong {
  margin: 8px 0 4px;
  font-size: 58px;
  line-height: 1;
}

.hero-card small {
  margin-bottom: 14px;
  color: var(--muted);
}

.public-filter {
  margin-bottom: 16px;
}

.accuracy-strip {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 12px;
  margin-bottom: 24px;
}

.accuracy-strip > div {
  padding: 14px 16px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.86);
  box-shadow: var(--shadow-soft);
}

.accuracy-strip span {
  display: block;
  color: var(--muted);
  font-size: 12px;
  font-weight: 800;
}

.accuracy-strip strong {
  display: block;
  margin: 4px 0 2px;
  font-size: 26px;
  color: var(--ink);
}

.accuracy-strip small {
  display: block;
  color: var(--muted);
  font-size: 12px;
}

.match-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 14px;
}

.match-card {
  position: relative;
  display: grid;
  gap: 16px;
  min-height: 218px;
  padding: 18px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.98), rgba(244, 247, 239, 0.98)),
    #fff;
  box-shadow: var(--shadow-soft);
  overflow: hidden;
  transition: transform 180ms ease, box-shadow 180ms ease, border-color 180ms ease;
}

.match-card::after {
  content: "";
  position: absolute;
  right: -34px;
  top: -34px;
  width: 118px;
  height: 118px;
  border-radius: 50%;
  border: 1px solid rgba(17, 91, 58, 0.16);
}

.match-card:hover {
  transform: translateY(-4px);
  border-color: rgba(17, 91, 58, 0.38);
  box-shadow: var(--shadow);
}

.match-card__top,
.match-time {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  color: var(--muted);
  font-size: 13px;
}

.match-card__top b {
  color: var(--pitch);
}

.teams {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  gap: 10px;
  font-size: 22px;
}

.teams strong:last-child {
  text-align: right;
}

.teams em {
  color: var(--muted);
  font-style: normal;
  font-size: 12px;
  font-weight: 900;
}

.odds-strip {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

.odds-strip span {
  padding: 10px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: #fff;
  font-size: 18px;
  font-weight: 900;
}

.odds-strip small {
  display: block;
  margin-bottom: 4px;
  color: var(--muted);
  font-size: 11px;
  font-weight: 800;
}

.confidence-strip {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.confidence-strip .badge {
  padding: 4px 8px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 800;
  background: rgba(0, 0, 0, 0.06);
  color: var(--ink);
}

.badge-confidence {
  background: rgba(17, 91, 58, 0.18);
  color: var(--pitch);
}

.badge-risk-high {
  background: rgba(180, 65, 62, 0.18);
  color: #b0413e;
}

.badge-risk-medium {
  background: rgba(244, 191, 79, 0.32);
  color: #8b5d0b;
}

.badge-risk-low {
  background: rgba(191, 215, 93, 0.32);
  color: #4d5a18;
}

.badge-risk-unknown {
  background: rgba(0, 0, 0, 0.06);
  color: var(--muted);
}

@media (max-width: 820px) {
  .public-top,
  .public-hero {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
