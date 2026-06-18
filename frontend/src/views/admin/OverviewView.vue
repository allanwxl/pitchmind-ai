<template>
  <section class="page">
    <div class="page-header">
      <div>
        <p class="page-kicker">Command Center</p>
        <h1 class="page-title">运营总览</h1>
        <p class="page-subtitle">实时呈现今日比赛、待审报告、采集与 AI 调用的运行状态，作为运营和开发的统一入口。</p>
      </div>
      <el-button type="primary" :icon="Sparkles" @click="router.push('/admin/reports')">生成报告</el-button>
    </div>

    <div v-if="dashboard" class="summary-grid">
      <div class="summary-card">
        <span>今日比赛</span>
        <strong>{{ dashboard.todayMatches }}</strong>
        <small>按本地日切分</small>
      </div>
      <div class="summary-card">
        <span>待审报告</span>
        <strong :class="dashboard.pendingReports > 0 ? 'is-risk' : ''">{{ dashboard.pendingReports }}</strong>
        <small>草稿 + 待审核</small>
      </div>
      <div class="summary-card">
        <span>今日已发布</span>
        <strong>{{ dashboard.publishedToday }}</strong>
        <small>用户端可见</small>
      </div>
      <div class="summary-card">
        <span>采集失败率</span>
        <strong :class="dashboard.failedRuns > 0 ? 'is-risk' : ''">{{ failureRate }}%</strong>
        <small>近 24h {{ dashboard.totalRuns }} 次运行</small>
      </div>
      <div class="summary-card">
        <span>AI 调用</span>
        <strong>{{ dashboard.aiCallSummary.totalCalls }}</strong>
        <small>近 24h，失败 {{ dashboard.aiCallSummary.failedCalls }}</small>
      </div>
      <div class="summary-card">
        <span>估算成本</span>
        <strong>¥ {{ formatCost(dashboard.aiCallSummary.estimatedCost) }}</strong>
        <small>近 5 次调用</small>
      </div>
    </div>

    <div class="overview-grid">
      <section class="modern-panel panel-pad">
        <div class="section-title">
          <h2>最近报告</h2>
          <span class="status-pill">Latest 5</span>
        </div>
        <div v-if="dashboard?.recentReports?.length" class="latest-list">
          <div v-for="item in dashboard.recentReports" :key="item.id" class="latest-item">
            <div>
              <strong>{{ item.homeTeam || '#' + item.matchId }} vs {{ item.awayTeam || '-' }}</strong>
              <span>{{ item.leagueName || '-' }} · {{ directionLabel(item.predictionDirection) }} · 信心 {{ item.confidenceScore ?? '-' }}</span>
            </div>
            <span :class="['status-pill', statusTone(item.status)]">{{ statusLabel(item.status) }}</span>
          </div>
        </div>
        <el-empty v-else description="暂无报告" />
      </section>

      <section class="modern-panel panel-pad">
        <div class="section-title">
          <h2>采集任务运行</h2>
          <span class="status-pill">Latest 8</span>
        </div>
        <div v-if="dashboard?.recentRuns?.length" class="latest-list">
          <div v-for="item in dashboard.recentRuns" :key="item.id" class="latest-item">
            <div>
              <strong>{{ item.jobCode }}</strong>
              <span>耗时 {{ item.durationMs }}ms · 成功 {{ item.successCount }} / 失败 {{ item.failureCount }}</span>
            </div>
            <span :class="['status-pill', runTone(item.status)]">{{ runLabel(item.status) }}</span>
          </div>
        </div>
        <el-empty v-else description="暂无运行" />
      </section>
    </div>

    <section class="modern-panel panel-pad nav-row">
      <div class="section-title">
        <h2>快速入口</h2>
        <span class="status-pill">Shortcut</span>
      </div>
      <div class="nav-grid">
        <RouterLink class="nav-card" to="/admin/matches">比赛与赔率</RouterLink>
        <RouterLink class="nav-card" to="/admin/reports">报告审核</RouterLink>
        <RouterLink class="nav-card" to="/admin/hit-rate">命中率看板</RouterLink>
        <RouterLink class="nav-card" to="/admin/ai-call-logs">AI 调用日志</RouterLink>
        <RouterLink class="nav-card" to="/admin/crawler-jobs">采集任务</RouterLink>
        <RouterLink class="nav-card" to="/admin/operation-logs">操作日志</RouterLink>
      </div>
    </section>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Sparkles } from 'lucide-vue-next'
import { api } from '../../utils/api'
import type { OverviewDashboard } from '../../types'

const router = useRouter()
const dashboard = ref<OverviewDashboard | null>(null)

onMounted(load)

async function load() {
  try {
    dashboard.value = await api.get<OverviewDashboard>('/admin/overview/dashboard')
  } catch {
    dashboard.value = null
  }
}

const failureRate = computed(() => {
  if (!dashboard.value) return '-'
  return (dashboard.value.failureRate * 100).toFixed(1)
})

function formatCost(value: number) {
  return value.toFixed(4)
}

function statusLabel(status: string) {
  const labels: Record<string, string> = {
    draft: '草稿',
    pending_review: '待审核',
    published: '已发布',
    rejected: '已驳回'
  }
  return labels[status] || status
}

function statusTone(status: string) {
  if (status === 'published') return ''
  if (status === 'rejected') return 'is-off'
  return 'is-risk'
}

function runLabel(status: string) {
  const labels: Record<string, string> = {
    success: '成功',
    failed: '失败',
    running: '执行中',
    skipped: '跳过'
  }
  return labels[status] || status
}

function runTone(status: string) {
  if (status === 'success') return ''
  if (status === 'failed') return 'is-off'
  return 'is-risk'
}

function directionLabel(value?: string) {
  const labels: Record<string, string> = { home_win: '主胜', draw: '平局', away_win: '客胜' }
  return labels[value || ''] || '-'
}
</script>

<style scoped>
.overview-grid {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 16px;
  margin-top: 16px;
}

.latest-list {
  display: grid;
  gap: 10px;
}

.latest-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  background: var(--panel-soft);
}

.latest-item strong {
  display: block;
}

.latest-item span {
  display: block;
  margin-top: 4px;
  color: var(--muted);
  font-size: 12px;
}

.nav-row {
  margin-top: 16px;
}

.nav-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 12px;
}

.nav-card {
  padding: 14px 16px;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  background: rgba(255, 255, 255, 0.74);
  text-align: center;
  color: var(--ink);
  font-weight: 700;
  transition: transform 180ms ease, box-shadow 180ms ease, border-color 180ms ease;
}

.nav-card:hover {
  transform: translateY(-2px);
  border-color: rgba(17, 91, 58, 0.38);
  box-shadow: var(--shadow);
}

.is-risk {
  color: #b9850b;
}

.is-off {
  color: #b0413e;
}

@media (max-width: 980px) {
  .overview-grid {
    grid-template-columns: 1fr;
  }
}
</style>
