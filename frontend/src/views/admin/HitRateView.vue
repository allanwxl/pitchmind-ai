<template>
  <section class="page">
    <div class="page-header">
      <div>
        <p class="page-kicker">Stage F</p>
        <h1 class="page-title">命中率看板</h1>
        <p class="page-subtitle">阶段 F：基于已发布报告与赛果，统计胜平负/比分/任一命中，附带 Wilson 置信区间、偏差分析、CSV 导出。</p>
      </div>
      <div class="header-actions">
        <el-select v-model="groupBy" placeholder="分组维度" style="width: 150px" @change="loadBreakdown">
          <el-option label="按赛事" value="league" />
          <el-option label="按风险等级" value="risk" />
          <el-option label="按月" value="month" />
        </el-select>
        <el-button :icon="Download" @click="exportCsv">导出 CSV</el-button>
      </div>
    </div>

    <div class="summary-grid">
      <div class="summary-card">
        <span>报告总数</span>
        <strong>{{ overview?.totalReports ?? 0 }}</strong>
        <small>已评估 {{ overview?.evaluatedReports ?? 0 }}</small>
      </div>
      <div class="summary-card">
        <span>胜平负命中</span>
        <strong>{{ formatRate(overview?.winDrawWinHitRate) }}%</strong>
        <small>Wilson {{ formatRate(overview?.wilsonLower) }}% - {{ formatRate(overview?.wilsonUpper) }}%</small>
      </div>
      <div class="summary-card">
        <span>比分命中</span>
        <strong>{{ formatRate(overview?.scoreHitRate) }}%</strong>
        <small>平均信心 {{ overview?.averageConfidence ?? 0 }}</small>
      </div>
      <div class="summary-card">
        <span>任一命中</span>
        <strong>{{ formatRate(overview?.anyHitRate) }}%</strong>
        <small>高风险 {{ overview?.riskDistribution?.high ?? 0 }} / 中 {{ overview?.riskDistribution?.medium ?? 0 }} / 低 {{ overview?.riskDistribution?.low ?? 0 }}</small>
      </div>
    </div>

    <div class="data-panel">
      <h3>分组命中率</h3>
      <el-table :data="breakdown" v-loading="loading" empty-text="暂无样本">
        <el-table-column prop="dimension" label="维度" min-width="180" />
        <el-table-column prop="sampleSize" label="样本数" width="120" />
        <el-table-column label="胜平负" min-width="220">
          <template #default="{ row }">
            <div class="rate-line">
              <strong>{{ formatRate(row.winDrawWinHitRate) }}%</strong>
              <small>Wilson {{ formatRate(row.wilsonLower) }}% - {{ formatRate(row.wilsonUpper) }}%</small>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="比分" width="120">
          <template #default="{ row }">{{ formatRate(row.scoreHitRate) }}%</template>
        </el-table-column>
        <el-table-column label="任一命中" width="120">
          <template #default="{ row }">{{ formatRate(row.anyHitRate) }}%</template>
        </el-table-column>
      </el-table>
    </div>

    <div class="data-panel">
      <h3>预测偏差</h3>
      <div v-if="bias" class="bias-grid">
        <div>
          <span>Brier Score</span>
          <strong>{{ formatRate(bias.brierScore) }}</strong>
          <small>0 表示完美，0.25 表示随机</small>
        </div>
        <div>
          <span>过度自信</span>
          <strong :class="bias.overConfidence > 0 ? 'is-risk' : ''">{{ formatRate(bias.overConfidence) }}</strong>
          <small>高信心命中率 - 整体命中率</small>
        </div>
        <div>
          <span>冷门漏判</span>
          <strong>{{ formatRate(bias.coldMissRate) }}</strong>
          <small>高风险比赛实际爆冷占比</small>
        </div>
        <div>
          <span>高信心样本</span>
          <strong>{{ bias.highConfidenceSamples }}</strong>
          <small>信心指数 ≥ 75</small>
        </div>
        <div>
          <span>高风险样本</span>
          <strong>{{ bias.highRiskSamples }}</strong>
          <small>含"高风险"标注</small>
        </div>
      </div>
      <el-empty v-else description="暂无偏差数据" />
    </div>

    <div class="data-panel">
      <h3>命中明细</h3>
      <el-table :data="records" v-loading="loading" empty-text="暂无明细">
        <el-table-column prop="evaluatedAt" label="评估时间" min-width="170" />
        <el-table-column label="比赛" min-width="220">
          <template #default="{ row }">
            <div class="match-cell">
              <span class="status-pill">{{ row.leagueName || '-' }}</span>
              <strong>{{ row.homeTeam }} vs {{ row.awayTeam }}</strong>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="预测" min-width="160">
          <template #default="{ row }">
            <div>{{ directionLabel(row.predictionDirection) }}</div>
            <small class="subtle">比分 {{ row.predictedScore || '-' }}</small>
          </template>
        </el-table-column>
        <el-table-column label="实际" min-width="140">
          <template #default="{ row }">
            <div>{{ directionLabel(row.actualResult) }}</div>
            <small class="subtle">{{ row.actualScore || '-' }}</small>
          </template>
        </el-table-column>
        <el-table-column label="胜平负" width="100">
          <template #default="{ row }"><el-tag :type="row.winDrawWinHit === 1 ? 'success' : 'danger'" effect="plain" size="small">{{ row.winDrawWinHit === 1 ? '命中' : '未中' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="比分" width="100">
          <template #default="{ row }"><el-tag :type="row.scoreHit === 1 ? 'success' : 'danger'" effect="plain" size="small">{{ row.scoreHit === 1 ? '命中' : '未中' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="confidenceScore" label="信心" width="80" />
        <el-table-column prop="riskLevel" label="风险" width="110" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === 'evaluated' ? 'success' : 'info'" effect="plain" size="small">{{ row.status === 'evaluated' ? '已评估' : row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Download } from 'lucide-vue-next'
import { api } from '../../utils/api'
import type { AccuracyBreakdownItem, AccuracyOverview, AccuracyRecord, BiasAnalysis } from '../../types'

const overview = ref<AccuracyOverview | null>(null)
const breakdown = ref<AccuracyBreakdownItem[]>([])
const records = ref<AccuracyRecord[]>([])
const bias = ref<BiasAnalysis | null>(null)
const groupBy = ref('league')
const loading = ref(false)

onMounted(async () => {
  await reload()
})

async function reload() {
  loading.value = true
  try {
    await Promise.all([loadOverview(), loadBreakdown(), loadRecords(), loadBias()])
  } finally {
    loading.value = false
  }
}

async function loadOverview() {
  overview.value = await api.get<AccuracyOverview>('/admin/hit-rate/overview')
}

async function loadBreakdown() {
  breakdown.value = await api.get<AccuracyBreakdownItem[]>('/admin/hit-rate/breakdown', {
    params: { groupBy: groupBy.value }
  })
}

async function loadRecords() {
  records.value = await api.get<AccuracyRecord[]>('/admin/hit-rate/records', { params: { limit: 30 } })
}

async function loadBias() {
  bias.value = await api.get<BiasAnalysis>('/admin/hit-rate/bias')
}

function formatRate(value?: number) {
  if (value === null || value === undefined) return '-'
  return (value * 100).toFixed(2)
}

function directionLabel(value?: string) {
  const labels: Record<string, string> = {
    home_win: '主胜',
    draw: '平局',
    away_win: '客胜'
  }
  return labels[value || ''] || '-'
}

async function exportCsv() {
  const blob = await fetch('/admin/hit-rate/export', { headers: { Authorization: `Bearer ${localStorage.getItem('football_admin_token') || ''}` } }).then((r) => r.blob())
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = 'hit-rate-export.csv'
  link.click()
  URL.revokeObjectURL(url)
  ElMessage.success('CSV 已开始下载')
}
</script>

<style scoped>
.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.rate-line {
  display: grid;
  gap: 4px;
}

.rate-line small {
  color: var(--muted);
}

.bias-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 12px;
}

.bias-grid > div {
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 14px 16px;
  background: var(--panel-soft);
}

.bias-grid span {
  display: block;
  color: var(--muted);
  font-size: 12px;
}

.bias-grid strong {
  display: block;
  margin-top: 6px;
  font-size: 22px;
  color: var(--ink);
}

.bias-grid small {
  display: block;
  margin-top: 4px;
  color: var(--muted);
}

.match-cell {
  display: grid;
  gap: 4px;
}

.subtle {
  color: var(--muted);
}

.is-risk {
  color: #b0413e;
}
</style>
