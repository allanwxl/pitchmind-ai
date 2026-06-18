<template>
  <section class="page">
    <div class="page-header">
      <div>
        <p class="page-kicker">AI 分析审核</p>
        <h1 class="page-title">分析报告</h1>
        <p class="page-subtitle">阶段 E 接入结构化 JSON、报告审核队列与合规增强，运营可一键送审、驳回、发布。</p>
      </div>
      <el-button type="primary" :icon="Sparkles" @click="openGenerate">生成报告</el-button>
    </div>

    <div class="summary-grid">
      <div class="summary-card">
        <span>报告总数</span>
        <strong>{{ page.total }}</strong>
        <small>当前筛选结果</small>
      </div>
      <div class="summary-card">
        <span>草稿</span>
        <strong>{{ statusCount.draft }}</strong>
        <small>等待人工审核</small>
      </div>
      <div class="summary-card">
        <span>待审/已发布</span>
        <strong>{{ statusCount.reviewed }}/{{ statusCount.published }}</strong>
        <small>审核流转</small>
      </div>
      <div class="summary-card">
        <span>平均信心</span>
        <strong>{{ averageConfidence }}</strong>
        <small>仅统计当前页</small>
      </div>
    </div>

    <div class="toolbar">
      <el-input-number v-model="query.matchId" placeholder="比赛 ID" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 170px">
        <el-option label="草稿" value="draft" />
        <el-option label="待审核" value="pending_review" />
        <el-option label="已发布" value="published" />
        <el-option label="已驳回" value="rejected" />
      </el-select>
      <el-button :icon="Search" @click="load">筛选</el-button>
    </div>

    <div class="data-panel">
      <el-table :data="page.items" v-loading="loading">
        <el-table-column prop="id" label="ID" width="90" />
        <el-table-column prop="matchId" label="比赛 ID" width="110" />
        <el-table-column label="概率概览" min-width="260">
          <template #default="{ row }">
            <div class="prob-line">
              <span>主 {{ row.homeWinProbability ?? '-' }}%</span>
              <span>平 {{ row.drawProbability ?? '-' }}%</span>
              <span>客 {{ row.awayWinProbability ?? '-' }}%</span>
            </div>
            <div v-if="row.recommendation" class="hint">推荐：{{ row.recommendation }}</div>
          </template>
        </el-table-column>
        <el-table-column label="结构化" min-width="120">
          <template #default="{ row }">
            <el-tag v-if="row.structuredJson" effect="plain" type="success" size="small">已解析</el-tag>
            <el-tag v-else effect="plain" type="info" size="small">未解析</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="confidenceScore" label="信心" width="80" />
        <el-table-column prop="riskLevel" label="风险" width="110" />
        <el-table-column label="合规" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.complianceStatus === 'passed'" type="success" size="small" effect="plain">通过</el-tag>
            <el-tag v-else-if="row.complianceStatus === 'needs_review'" type="warning" size="small" effect="plain">待复核</el-tag>
            <el-tag v-else size="small" effect="plain">{{ row.complianceStatus || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <span :class="['status-pill', statusPillClass(row.status)]">
              {{ statusLabel(row.status) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="generatedAt" label="生成时间" min-width="170" />
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Eye" @click="openPreview(row)">预览</el-button>
            <el-button v-if="row.status === 'draft'" link type="primary" :icon="Send" @click="submitForReview(row)">送审</el-button>
            <el-button v-if="row.status === 'pending_review' || row.status === 'draft'" link type="success" :icon="CheckCircle2" @click="publish(row)">发布</el-button>
            <el-button v-if="row.status !== 'published' && row.status !== 'rejected'" link type="danger" :icon="Ban" @click="reject(row)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.pageSize"
          layout="total, sizes, prev, pager, next"
          :total="page.total"
          @change="load"
        />
      </div>
    </div>

    <el-dialog v-model="generateDialog" title="生成 AI 分析报告" width="520px" append-to-body align-center>
      <el-form label-position="top">
        <el-form-item label="比赛 ID"><el-input-number v-model="generateForm.matchId" :min="1" /></el-form-item>
        <el-form-item label="指定智能体 ID">
          <el-select v-model="generateForm.agentIds" multiple clearable placeholder="留空则按全部启用智能体执行">
            <el-option v-for="agent in agents" :key="agent.id" :label="`${agent.sortOrder}. ${agent.name}`" :value="agent.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="generateDialog = false">取消</el-button>
        <el-button type="primary" :loading="generating" @click="generate">开始生成</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rejectDialog" title="驳回报告" width="520px" append-to-body align-center>
      <el-form label-position="top">
        <el-form-item label="驳回原因"><el-input v-model="rejectForm.rejectReason" type="textarea" :rows="3" placeholder="请填写驳回原因" /></el-form-item>
        <el-form-item label="人工确认合规">
          <el-switch v-model="rejectForm.humanConfirmed" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialog = false">取消</el-button>
        <el-button type="danger" :loading="rejecting" @click="confirmReject">确认驳回</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="previewDialog" title="报告预览" width="960px" append-to-body align-center>
      <div v-if="activeReport" class="page">
        <div class="metric-row">
          <div class="metric"><span>主胜概率</span><strong>{{ activeReport.homeWinProbability ?? '-' }}%</strong></div>
          <div class="metric"><span>平局概率</span><strong>{{ activeReport.drawProbability ?? '-' }}%</strong></div>
          <div class="metric"><span>客胜概率</span><strong>{{ activeReport.awayWinProbability ?? '-' }}%</strong></div>
          <div class="metric"><span>信心指数</span><strong>{{ activeReport.confidenceScore ?? '-' }}</strong></div>
          <div class="metric"><span>风险等级</span><strong>{{ activeReport.riskLevel || '-' }}</strong></div>
          <div class="metric"><span>推荐方向</span><strong>{{ activeReport.recommendation || '-' }}</strong></div>
        </div>
        <div v-if="activeReport.structuredJson" class="json-card">
          <h4>结构化 JSON</h4>
          <pre>{{ activeReport.structuredJson }}</pre>
        </div>
        <div v-if="activeReport.keyFactors && activeReport.keyFactors.length" class="factor-card">
          <h4>关键依据</h4>
          <ul>
            <li v-for="(item, index) in activeReport.keyFactors" :key="index">{{ item }}</li>
          </ul>
        </div>
        <div v-if="activeReport.complianceDetailJson" class="json-card">
          <h4>合规复核</h4>
          <pre>{{ activeReport.complianceDetailJson }}</pre>
        </div>
        <div v-if="activeReport.rejectReason" class="reject-reason">
          <strong>驳回原因：</strong>{{ activeReport.rejectReason }}
        </div>
        <article class="report-content">{{ activeReport.reportContent }}</article>
      </div>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Ban, CheckCircle2, Eye, Search, Send, Sparkles } from 'lucide-vue-next'
import { api, type PageResult } from '../../utils/api'
import type { AiAgent, Report } from '../../types'

const loading = ref(false)
const generating = ref(false)
const rejecting = ref(false)
const generateDialog = ref(false)
const previewDialog = ref(false)
const rejectDialog = ref(false)
const agents = ref<AiAgent[]>([])
const activeReport = ref<Report | null>(null)
const query = reactive({ page: 1, pageSize: 20, matchId: undefined as number | undefined, status: '' })
const page = reactive<PageResult<Report>>({ items: [], page: 1, pageSize: 20, total: 0 })
const generateForm = reactive({ matchId: undefined as number | undefined, agentIds: [] as number[] })
const rejectForm = reactive({ reportId: undefined as number | undefined, rejectReason: '', humanConfirmed: 0 })

const statusCount = computed(() => ({
  draft: page.items.filter((item) => item.status === 'draft').length,
  reviewed: page.items.filter((item) => item.status === 'pending_review').length,
  published: page.items.filter((item) => item.status === 'published').length
}))

const averageConfidence = computed(() => {
  const values = page.items.map((item) => item.confidenceScore).filter((value): value is number => typeof value === 'number')
  if (!values.length) return '-'
  return Math.round(values.reduce((sum, value) => sum + value, 0) / values.length)
})

onMounted(() => {
  load()
  loadAgents()
})

async function load() {
  loading.value = true
  try {
    const data = await api.get<PageResult<Report>>('/admin/reports', { params: query })
    Object.assign(page, data)
  } finally {
    loading.value = false
  }
}

async function loadAgents() {
  agents.value = await api.get<AiAgent[]>('/admin/agents')
}

function openGenerate() {
  Object.assign(generateForm, { matchId: undefined, agentIds: [] })
  generateDialog.value = true
}

async function generate() {
  if (!generateForm.matchId) {
    ElMessage.warning('请输入比赛 ID')
    return
  }
  generating.value = true
  try {
    const report = await api.post<Report>('/admin/reports/generate', generateForm)
    ElMessage.success('报告已生成草稿')
    generateDialog.value = false
    activeReport.value = report
    previewDialog.value = true
    load()
  } finally {
    generating.value = false
  }
}

function openPreview(row: Report) {
  activeReport.value = row
  previewDialog.value = true
}

async function submitForReview(row: Report) {
  await api.post(`/admin/reports/${row.id}/submit-review`, { humanConfirmed: 1 })
  ElMessage.success('已送审')
  load()
}

async function publish(row: Report) {
  await api.post(`/admin/reports/${row.id}/publish`)
  ElMessage.success('已发布')
  load()
}

function reject(row: Report) {
  rejectForm.reportId = row.id
  rejectForm.rejectReason = ''
  rejectForm.humanConfirmed = 1
  rejectDialog.value = true
}

async function confirmReject() {
  if (!rejectForm.rejectReason.trim()) {
    ElMessage.warning('请填写驳回原因')
    return
  }
  if (!rejectForm.reportId) return
  rejecting.value = true
  try {
    await api.post(`/admin/reports/${rejectForm.reportId}/reject`, {
      humanConfirmed: rejectForm.humanConfirmed,
      rejectReason: rejectForm.rejectReason
    })
    ElMessage.success('已驳回')
    rejectDialog.value = false
    load()
  } finally {
    rejecting.value = false
  }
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

function statusPillClass(status: string) {
  if (status === 'rejected') return 'is-off'
  if (status === 'draft') return 'is-risk'
  if (status === 'pending_review') return 'is-warn'
  return ''
}
</script>

<style scoped>
.pager {
  display: flex;
  justify-content: flex-end;
  padding: 12px;
}

.prob-line {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.prob-line span {
  padding: 5px 8px;
  border-radius: 999px;
  background: var(--panel-soft);
  color: var(--pitch);
  font-size: 12px;
  font-weight: 800;
}

.hint {
  margin-top: 4px;
  color: var(--ink-soft);
  font-size: 12px;
}

.json-card,
.factor-card,
.reject-reason {
  background: var(--panel-soft);
  border-radius: 12px;
  padding: 12px 16px;
  margin: 12px 0;
}

.json-card pre {
  white-space: pre-wrap;
  word-break: break-all;
  font-family: "Avenir Next", "PingFang SC", monospace;
  font-size: 12px;
  color: var(--ink);
  max-height: 220px;
  overflow: auto;
}

.factor-card ul {
  margin: 0;
  padding-left: 20px;
}

.reject-reason {
  color: #b0413e;
}

.is-warn {
  background: rgba(244, 191, 79, 0.18);
  color: #b9850b;
}
</style>
