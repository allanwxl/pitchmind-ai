<template>
  <section class="page ai-call-log-page">
    <div class="page-header">
      <div>
        <p class="page-kicker">Model Telemetry</p>
        <h1 class="page-title">AI 调用日志</h1>
        <p class="page-subtitle">按服务商、智能体、比赛和时间追踪模型调用结果，快速定位慢调用、失败原因和 Token 消耗。</p>
      </div>
      <el-button :icon="RefreshCw" @click="reload">刷新</el-button>
    </div>

    <div class="summary-grid">
      <div class="summary-card">
        <span>调用次数</span>
        <strong>{{ summary.totalCalls }}</strong>
        <small>当前筛选范围</small>
      </div>
      <div class="summary-card">
        <span>成功率</span>
        <strong>{{ summary.successRate }}%</strong>
        <small>{{ summary.successCalls }} 成功 / {{ summary.failedCalls }} 失败</small>
      </div>
      <div class="summary-card">
        <span>Token 总量</span>
        <strong>{{ summary.totalTokens }}</strong>
        <small>输入 {{ summary.promptTokens }} / 输出 {{ summary.completionTokens }}</small>
      </div>
      <div class="summary-card">
        <span>估算成本</span>
        <strong>{{ totalCostDisplay }}</strong>
        <small>平均耗时 {{ summary.averageLatencyMs }}ms</small>
      </div>
    </div>

    <div v-if="summary.providerBreakdown && summary.providerBreakdown.length" class="data-panel breakdown-panel">
      <h3>服务商成本分布</h3>
      <el-table :data="summary.providerBreakdown" size="small" empty-text="暂无数据">
        <el-table-column label="服务商" min-width="200">
          <template #default="{ row }">{{ row.providerName || `#${row.providerId}` }}</template>
        </el-table-column>
        <el-table-column prop="calls" label="调用次数" width="120" />
        <el-table-column prop="totalTokens" label="Token 总量" width="140" />
        <el-table-column label="估算成本" min-width="140">
          <template #default="{ row }">{{ formatCost(row.estimatedCost) }}</template>
        </el-table-column>
      </el-table>
    </div>

    <div class="toolbar telemetry-toolbar">
      <el-select v-model="query.providerId" clearable placeholder="AI 服务商" @change="resetAndLoad">
        <el-option v-for="provider in providers" :key="provider.id" :label="`${provider.name} / ${provider.modelName}`" :value="provider.id" />
      </el-select>
      <el-select v-model="query.agentId" clearable placeholder="智能体" @change="resetAndLoad">
        <el-option v-for="agent in agents" :key="agent.id" :label="agent.name" :value="agent.id" />
      </el-select>
      <el-input-number v-model="query.matchId" placeholder="比赛 ID" :min="1" @change="resetAndLoad" />
      <el-select v-model="query.success" clearable placeholder="结果" @change="resetAndLoad">
        <el-option label="成功" :value="1" />
        <el-option label="失败" :value="0" />
      </el-select>
      <el-date-picker
        v-model="timeRange"
        type="datetimerange"
        value-format="YYYY-MM-DDTHH:mm:ss"
        start-placeholder="开始时间"
        end-placeholder="结束时间"
        @change="resetAndLoad"
      />
      <el-button :icon="Search" @click="resetAndLoad">筛选</el-button>
    </div>

    <div class="data-panel">
      <el-table :data="page.items" v-loading="loading" row-key="id">
        <el-table-column prop="createdAt" label="时间" min-width="172" />
        <el-table-column label="服务商/模型" min-width="220">
          <template #default="{ row }">
            <div>{{ row.providerName || `#${row.providerId || '-'}` }}</div>
            <small class="subtle">{{ row.modelName || '-' }}</small>
          </template>
        </el-table-column>
        <el-table-column label="智能体" min-width="150">
          <template #default="{ row }">{{ row.agentName || `#${row.agentId || '-'}` }}</template>
        </el-table-column>
        <el-table-column prop="matchId" label="比赛 ID" width="100" />
        <el-table-column label="Token" width="136">
          <template #default="{ row }">
            <span class="mono-text">{{ row.totalTokens }}</span>
            <small class="subtle"> {{ row.promptTokens }}/{{ row.completionTokens }}</small>
          </template>
        </el-table-column>
        <el-table-column label="成本" width="120">
          <template #default="{ row }">{{ formatCost(row.estimatedCost) }}</template>
        </el-table-column>
        <el-table-column label="重试" width="80">
          <template #default="{ row }">{{ row.retryCount ?? 0 }}</template>
        </el-table-column>
        <el-table-column label="耗时" width="100">
          <template #default="{ row }">{{ row.latencyMs }}ms</template>
        </el-table-column>
        <el-table-column label="结果" width="92">
          <template #default="{ row }">
            <span :class="['status-pill', row.success === 1 ? '' : 'is-risk']">{{ row.success === 1 ? '成功' : '失败' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="requestId" label="RequestId" min-width="190" show-overflow-tooltip />
        <el-table-column label="操作" width="96" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Eye" @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.pageSize"
          layout="total, sizes, prev, pager, next"
          :total="page.total"
          @change="reload"
        />
      </div>
    </div>

    <el-dialog v-model="detailVisible" title="AI 调用详情" width="760px" append-to-body align-center>
      <div v-if="activeLog" class="detail-grid">
        <div><span>服务商</span><strong>{{ activeLog.providerName || `#${activeLog.providerId || '-'}` }}</strong></div>
        <div><span>模型</span><strong>{{ activeLog.modelName || '-' }}</strong></div>
        <div><span>智能体</span><strong>{{ activeLog.agentName || `#${activeLog.agentId || '-'}` }}</strong></div>
        <div><span>比赛 ID</span><strong>{{ activeLog.matchId || '-' }}</strong></div>
        <div><span>结果</span><strong>{{ activeLog.success === 1 ? '成功' : '失败' }}</strong></div>
        <div><span>重试次数</span><strong>{{ activeLog.retryCount ?? 0 }}</strong></div>
        <div><span>输入 Token</span><strong>{{ activeLog.promptTokens }}</strong></div>
        <div><span>输出 Token</span><strong>{{ activeLog.completionTokens }}</strong></div>
        <div><span>总 Token</span><strong>{{ activeLog.totalTokens }}</strong></div>
        <div><span>单价/1K</span><strong>{{ formatCost(activeLog.unitPrice) }}</strong></div>
        <div><span>估算成本</span><strong>{{ formatCost(activeLog.estimatedCost) }}</strong></div>
        <div><span>耗时</span><strong>{{ activeLog.latencyMs }}ms</strong></div>
        <div class="full"><span>RequestId</span><strong class="mono-text">{{ activeLog.requestId || '-' }}</strong></div>
        <div v-if="activeLog.errorMessage" class="full risk-note">{{ activeLog.errorMessage }}</div>
      </div>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { Eye, RefreshCw, Search } from 'lucide-vue-next'
import { api, type PageResult } from '../../utils/api'
import type { AiAgent, AiCallLog, AiCallLogSummary, AiProvider } from '../../types'

const loading = ref(false)
const detailVisible = ref(false)
const activeLog = ref<AiCallLog | null>(null)
const timeRange = ref<[string, string] | null>(null)
const providers = ref<AiProvider[]>([])
const agents = ref<AiAgent[]>([])
const query = reactive({
  page: 1,
  pageSize: 20,
  providerId: undefined as number | undefined,
  agentId: undefined as number | undefined,
  matchId: undefined as number | undefined,
  success: undefined as number | undefined
})
const page = reactive<PageResult<AiCallLog>>({ items: [], page: 1, pageSize: 20, total: 0 })
const summary = reactive<AiCallLogSummary>({
  totalCalls: 0,
  successCalls: 0,
  failedCalls: 0,
  successRate: 0,
  totalTokens: 0,
  promptTokens: 0,
  completionTokens: 0,
  averageLatencyMs: 0,
  totalEstimatedCost: 0,
  providerBreakdown: []
})

const totalCostDisplay = computed(() => formatCost(summary.totalEstimatedCost))

onMounted(() => {
  reload()
  loadOptions()
})

async function reload() {
  await Promise.all([load(), loadSummary()])
}

async function load() {
  loading.value = true
  try {
    const data = await api.get<PageResult<AiCallLog>>('/admin/logs/ai-calls', { params: params() })
    Object.assign(page, data)
  } finally {
    loading.value = false
  }
}

async function loadSummary() {
  const data = await api.get<AiCallLogSummary>('/admin/logs/ai-calls/summary', { params: params(false) })
  Object.assign(summary, data)
}

async function loadOptions() {
  const [providerData, agentData] = await Promise.all([
    api.get<AiProvider[]>('/admin/ai/providers'),
    api.get<AiAgent[]>('/admin/agents')
  ])
  providers.value = providerData
  agents.value = agentData
}

function params(includePage = true) {
  return {
    ...(includePage ? { page: query.page, pageSize: query.pageSize } : {}),
    providerId: query.providerId,
    agentId: query.agentId,
    matchId: query.matchId,
    success: query.success,
    startTime: timeRange.value?.[0],
    endTime: timeRange.value?.[1]
  }
}

function resetAndLoad() {
  query.page = 1
  reload()
}

async function openDetail(row: AiCallLog) {
  activeLog.value = await api.get<AiCallLog>(`/admin/logs/ai-calls/${row.id}`)
  detailVisible.value = true
}

function formatCost(value?: number) {
  if (value === null || value === undefined) return '-'
  return `¥ ${value.toFixed(4)}`
}
</script>

<style scoped>
.telemetry-toolbar :deep(.el-select) {
  width: 170px;
}

.telemetry-toolbar :deep(.el-date-editor) {
  width: 360px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  padding: 12px;
}

.mono-text {
  font-family: "Avenir Next", "PingFang SC", monospace;
}

.subtle {
  color: var(--muted);
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.detail-grid > div {
  border: 1px solid var(--line);
  border-radius: 8px;
  padding: 12px;
  background: var(--panel-soft);
}

.detail-grid .full {
  grid-column: 1 / -1;
}

.breakdown-panel {
  margin-top: 16px;
  padding: 12px 16px;
}

.breakdown-panel h3 {
  margin: 0 0 12px;
  font-size: 14px;
  color: var(--ink-soft);
}

.detail-grid span {
  display: block;
  color: var(--muted);
  font-size: 12px;
  font-weight: 800;
}

.detail-grid strong {
  display: block;
  margin-top: 6px;
  color: var(--ink);
  word-break: break-word;
}
</style>
