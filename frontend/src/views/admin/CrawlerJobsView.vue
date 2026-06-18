<template>
  <section class="page crawler-page">
    <div class="page-header">
      <div>
        <p class="page-kicker">Stage D</p>
        <h1 class="page-title">采集任务</h1>
        <p class="page-subtitle">配置自动采集任务、绑定数据源与搜索服务、查看运行结果与失败原因。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增采集任务</el-button>
    </div>

    <div class="summary-grid">
      <div class="summary-card crawler-card">
        <span>任务总数</span>
        <strong>{{ items.length }}</strong>
        <small>已注册的采集与执行器</small>
      </div>
      <div class="summary-card crawler-card">
        <span>启用中</span>
        <strong>{{ enabledCount }}</strong>
        <small>当前可被定时调度触发</small>
      </div>
      <div class="summary-card crawler-card">
        <span>最近成功</span>
        <strong>{{ recentSuccess }}</strong>
        <small>已结束的运行</small>
      </div>
      <div class="summary-card crawler-card">
        <span>最近失败</span>
        <strong>{{ recentFailed }}</strong>
        <small>需要人工介入的运行</small>
      </div>
    </div>

    <div class="data-panel">
      <el-table :data="items" v-loading="loading">
        <el-table-column prop="jobCode" label="任务编码" min-width="170" />
        <el-table-column prop="jobName" label="任务名称" min-width="180" />
        <el-table-column label="类型" width="110">
          <template #default="{ row }">
            <el-tag effect="plain">{{ typeLabel(row.jobType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="数据源/搜索" min-width="200">
          <template #default="{ row }">
            <span class="mono-text" v-if="row.dataSourceId">数据源 #{{ row.dataSourceId }}</span>
            <span class="mono-text" v-else>内置数据源</span>
            <span class="mono-text" v-if="row.searchProviderId"> · 搜索 #{{ row.searchProviderId }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="cronExpression" label="Cron" min-width="150" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch :model-value="row.enabled === 1" @change="toggle(row)" />
          </template>
        </el-table-column>
        <el-table-column label="上次执行" min-width="190">
          <template #default="{ row }">
            <span class="mono-text">{{ row.lastRunAt || '-' }}</span>
            <el-tag v-if="row.lastRunStatus" :type="statusTag(row.lastRunStatus)" size="small" effect="plain">
              {{ statusLabel(row.lastRunStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Play" :loading="runningId === row.id" @click="runNow(row)">运行</el-button>
            <el-button link type="primary" :icon="History" @click="openRuns(row)">运行日志</el-button>
            <el-button link type="primary" :icon="Pencil" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="Trash2" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑采集任务' : '新增采集任务'" width="780px" append-to-body align-center>
      <el-form label-position="top">
        <div class="dialog-grid">
          <el-form-item label="任务编码"><el-input v-model="form.jobCode" placeholder="例如 INTERNAL_MATCH_DAILY" /></el-form-item>
          <el-form-item label="任务名称"><el-input v-model="form.jobName" placeholder="例如 内置赛程每日刷新" /></el-form-item>
          <el-form-item label="任务类型">
            <el-select v-model="form.jobType">
              <el-option v-for="item in jobTypes" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="数据源 ID（可空）">
            <el-input-number v-model="form.dataSourceId" :min="0" :max="999999" :controls="false" placeholder="留空使用内置数据源" />
          </el-form-item>
          <el-form-item label="搜索服务商 ID（可空）">
            <el-input-number v-model="form.searchProviderId" :min="0" :max="999999" :controls="false" placeholder="留空使用内置数据源" />
          </el-form-item>
          <el-form-item label="Cron 表达式"><el-input v-model="form.cronExpression" placeholder="0 0 8 * * *" /></el-form-item>
          <el-form-item label="启用"><el-switch v-model="form.enabled" /></el-form-item>
          <el-form-item label="优先级"><el-input-number v-model="form.priority" :min="0" /></el-form-item>
          <el-form-item label="超时(秒)"><el-input-number v-model="form.timeoutSeconds" :min="1" /></el-form-item>
          <el-form-item label="重试次数"><el-input-number v-model="form.maxRetry" :min="0" /></el-form-item>
          <el-form-item class="full" label="参数 JSON">
            <el-input v-model="form.paramsJson" type="textarea" :rows="3" placeholder='{"league": "Premier League", "daysAhead": 7}' />
          </el-form-item>
          <el-form-item class="full" label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="2" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="runsDrawer" :title="`运行日志：${currentJob?.jobName || ''}`" size="640px" append-to-body>
      <el-table :data="runs" v-loading="runsLoading" size="small">
        <el-table-column prop="startTime" label="开始时间" min-width="160" />
        <el-table-column prop="triggerType" label="触发" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" effect="plain" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="durationMs" label="耗时(ms)" width="100" />
        <el-table-column prop="retryCount" label="重试" width="60" />
        <el-table-column label="成功/失败" width="100">
          <template #default="{ row }">{{ row.successCount }} / {{ row.failureCount }}</template>
        </el-table-column>
        <el-table-column prop="message" label="摘要" min-width="180" show-overflow-tooltip />
        <el-table-column prop="errorMessage" label="错误" min-width="180" show-overflow-tooltip />
      </el-table>
    </el-drawer>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { History, Pencil, Play, Plus, Trash2 } from 'lucide-vue-next'
import { api } from '../../utils/api'
import type { CrawlerJob, CrawlerJobRun } from '../../types'

const jobTypes = [
  { label: '赛程', value: 'match' },
  { label: '赔率', value: 'odds' },
  { label: '新闻', value: 'news' },
  { label: '伤停', value: 'injury' },
  { label: '搜索', value: 'search' }
]

const items = ref<CrawlerJob[]>([])
const runs = ref<CrawlerJobRun[]>([])
const loading = ref(false)
const runsLoading = ref(false)
const saving = ref(false)
const runningId = ref<number | null>(null)
const dialogVisible = ref(false)
const runsDrawer = ref(false)
const editingId = ref<number | null>(null)
const currentJob = ref<CrawlerJob | null>(null)
const form = reactive({
  jobCode: '',
  jobName: '',
  jobType: 'match',
  dataSourceId: undefined as number | undefined,
  searchProviderId: undefined as number | undefined,
  cronExpression: '0 0 8 * * *',
  enabled: true,
  priority: 100,
  timeoutSeconds: 60,
  maxRetry: 2,
  paramsJson: '',
  remark: ''
})

const enabledCount = computed(() => items.value.filter((item) => item.enabled === 1).length)
const recentSuccess = computed(() => items.value.filter((item) => item.lastRunStatus === 'success').length)
const recentFailed = computed(() => items.value.filter((item) => item.lastRunStatus === 'failed').length)

onMounted(load)

async function load() {
  loading.value = true
  try {
    items.value = await api.get<CrawlerJob[]>('/admin/crawler/jobs')
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    jobCode: '',
    jobName: '',
    jobType: 'match',
    dataSourceId: undefined,
    searchProviderId: undefined,
    cronExpression: '0 0 8 * * *',
    enabled: true,
    priority: 100,
    timeoutSeconds: 60,
    maxRetry: 2,
    paramsJson: '',
    remark: ''
  })
  dialogVisible.value = true
}

function openEdit(row: CrawlerJob) {
  editingId.value = row.id
  Object.assign(form, {
    jobCode: row.jobCode,
    jobName: row.jobName,
    jobType: row.jobType,
    dataSourceId: row.dataSourceId ?? undefined,
    searchProviderId: row.searchProviderId ?? undefined,
    cronExpression: row.cronExpression || '0 0 8 * * *',
    enabled: row.enabled === 1,
    priority: row.priority,
    timeoutSeconds: row.timeoutSeconds,
    maxRetry: row.maxRetry,
    paramsJson: row.paramsJson || '',
    remark: row.remark || ''
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.jobCode.trim() || !form.jobName.trim()) {
    ElMessage.error('任务编码和任务名称不能为空')
    return
  }
  if (!validateJson(form.paramsJson, '参数 JSON')) return
  saving.value = true
  const payload = {
    jobCode: form.jobCode,
    jobName: form.jobName,
    jobType: form.jobType,
    dataSourceId: form.dataSourceId ?? null,
    searchProviderId: form.searchProviderId ?? null,
    cronExpression: form.cronExpression,
    enabled: form.enabled ? 1 : 0,
    priority: form.priority,
    timeoutSeconds: form.timeoutSeconds,
    maxRetry: form.maxRetry,
    paramsJson: form.paramsJson,
    remark: form.remark
  }
  try {
    if (editingId.value) await api.put(`/admin/crawler/jobs/${editingId.value}`, payload)
    else await api.post('/admin/crawler/jobs', payload)
    ElMessage.success('已保存')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function toggle(row: CrawlerJob) {
  await api.patch(`/admin/crawler/jobs/${row.id}/status`, { status: row.enabled === 1 ? 0 : 1 })
  load()
}

async function runNow(row: CrawlerJob) {
  runningId.value = row.id
  try {
    const result = await api.post<CrawlerJobRun>(`/admin/crawler/jobs/${row.id}/run`)
    if (result.status === 'success') {
      ElMessage.success(`执行完成：${result.message || '已成功'}`)
    } else if (result.status === 'failed') {
      ElMessage.warning(`执行失败：${result.errorMessage || '请查看运行日志'}`)
    } else {
      ElMessage.info(result.message || '执行结束')
    }
    load()
  } finally {
    runningId.value = null
  }
}

async function remove(row: CrawlerJob) {
  await ElMessageBox.confirm(`确认删除任务「${row.jobName}」？`, '提示', { type: 'warning' })
  await api.delete(`/admin/crawler/jobs/${row.id}`)
  ElMessage.success('已删除')
  load()
}

async function openRuns(row: CrawlerJob) {
  currentJob.value = row
  runsDrawer.value = true
  runsLoading.value = true
  try {
    runs.value = await api.get<CrawlerJobRun[]>(`/admin/crawler/jobs/${row.id}/runs/recent?limit=20`)
  } finally {
    runsLoading.value = false
  }
}

function typeLabel(value: string) {
  return jobTypes.find((item) => item.value === value)?.label || value
}

function statusLabel(status?: string) {
  switch (status) {
    case 'success':
      return '成功'
    case 'failed':
      return '失败'
    case 'skipped':
      return '跳过'
    case 'running':
      return '执行中'
    default:
      return status || '-'
  }
}

function statusTag(status?: string) {
  switch (status) {
    case 'success':
      return 'success'
    case 'failed':
      return 'danger'
    case 'running':
      return 'warning'
    default:
      return 'info'
  }
}

function validateJson(value: string, label: string) {
  if (!value.trim()) return true
  try {
    JSON.parse(value)
    return true
  } catch {
    ElMessage.error(`${label} 格式不正确`)
    return false
  }
}
</script>

<style scoped>
.crawler-page :deep(.el-tag) {
  border-radius: 999px;
  font-weight: 600;
}

.crawler-card:nth-child(1)::after {
  border-color: rgba(17, 91, 58, 0.24);
}

.crawler-card:nth-child(2)::after {
  border-color: rgba(61, 116, 155, 0.28);
}

.crawler-card:nth-child(3)::after {
  border-color: rgba(191, 215, 93, 0.42);
}

.crawler-card:nth-child(4)::after {
  border-color: rgba(183, 107, 22, 0.28);
}

.mono-text {
  font-family: "Avenir Next", "PingFang SC", monospace;
  color: #304039;
}

:deep(.el-dialog__body) {
  padding-top: 8px;
}
</style>
