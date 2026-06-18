<template>
  <section class="page data-source-page">
    <div class="page-header">
      <div>
        <p class="page-kicker">Data Intake</p>
        <h1 class="page-title">数据源</h1>
        <p class="page-subtitle">维护赛程、赔率、比分、新闻、伤停和历史数据接口，为后续自动采集任务提供统一入口。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增数据源</el-button>
    </div>

    <div class="summary-grid">
      <div class="summary-card intake-card">
        <span>数据源总数</span>
        <strong>{{ items.length }}</strong>
        <small>外部接口和采集入口</small>
      </div>
      <div class="summary-card intake-card">
        <span>启用中</span>
        <strong>{{ enabledCount }}</strong>
        <small>当前可被采集任务调用</small>
      </div>
      <div class="summary-card intake-card">
        <span>数据类型</span>
        <strong>{{ sourceTypeCount }}</strong>
        <small>赛程、赔率、新闻等覆盖面</small>
      </div>
      <div class="summary-card intake-card">
        <span>限流预算</span>
        <strong>{{ rateLimitTotal }}</strong>
        <small>每分钟请求合计</small>
      </div>
    </div>

    <div class="data-panel">
      <el-table :data="items" v-loading="loading">
        <el-table-column prop="name" label="名称" min-width="150" />
        <el-table-column label="类型" width="128">
          <template #default="{ row }">
            <el-tag effect="plain">{{ typeLabel(row.sourceType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="apiUrl" label="API 地址" min-width="260" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="mono-text">{{ row.apiUrl || '内部/手工数据源' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="认证" width="105">
          <template #default="{ row }">{{ authLabel(row.authType) }}</template>
        </el-table-column>
        <el-table-column prop="requestMethod" label="方法" width="84" />
        <el-table-column prop="rateLimitPerMinute" label="限流/分钟" width="110" />
        <el-table-column prop="priority" label="优先级" width="90" />
        <el-table-column label="密钥轮换" min-width="170">
          <template #default="{ row }">{{ row.keyRotatedAt || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><el-switch :model-value="row.status === 1" @change="toggle(row)" /></template>
        </el-table-column>
        <el-table-column label="操作" width="178" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Wifi" :loading="testingId === row.id" @click="testConnection(row)">测试</el-button>
            <el-button link type="primary" :icon="Pencil" @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑数据源' : '新增数据源'" width="760px" append-to-body align-center>
      <el-form label-position="top">
        <div class="dialog-grid">
          <el-form-item label="数据源名称"><el-input v-model="form.name" placeholder="例如 Opta 赛程接口" /></el-form-item>
          <el-form-item label="数据类型">
            <el-select v-model="form.sourceType">
              <el-option v-for="item in sourceTypes" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item class="full" label="API 地址"><el-input v-model="form.apiUrl" placeholder="https://api.example.com/v1/matches" /></el-form-item>
          <el-form-item label="认证方式">
            <el-select v-model="form.authType">
              <el-option label="无需认证" value="none" />
              <el-option label="Bearer Token" value="bearer" />
              <el-option label="API Key Header" value="api_key_header" />
              <el-option label="API Key Query" value="api_key_query" />
              <el-option label="Basic Auth" value="basic" />
            </el-select>
          </el-form-item>
          <el-form-item label="API Key">
            <el-input v-model="form.apiKey" show-password :placeholder="editingId ? '留空则不修改' : '非免认证数据源必填'" />
          </el-form-item>
          <el-form-item label="请求方法">
            <el-select v-model="form.requestMethod">
              <el-option label="GET" value="GET" />
              <el-option label="POST" value="POST" />
              <el-option label="PUT" value="PUT" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态"><el-switch v-model="form.enabled" /></el-form-item>
          <el-form-item label="限流/分钟"><el-input-number v-model="form.rateLimitPerMinute" :min="0" /></el-form-item>
          <el-form-item label="优先级"><el-input-number v-model="form.priority" /></el-form-item>
          <el-form-item class="full" label="请求头 JSON">
            <el-input v-model="form.headersJson" type="textarea" :rows="3" placeholder='{"X-Source": "football-ai"}' />
          </el-form-item>
          <el-form-item class="full" label="查询参数 JSON">
            <el-input v-model="form.paramsJson" type="textarea" :rows="3" placeholder='{"league": "${leagueName}", "date": "${matchDate}"}' />
          </el-form-item>
          <el-form-item class="full" label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="记录数据覆盖范围、供应商联系人或采集注意事项" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { Pencil, Plus, Wifi } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { api } from '../../utils/api'
import type { ConnectionTestResult, DataSource } from '../../types'

const sourceTypes = [
  { label: '赛程', value: 'match_schedule' },
  { label: '赔率', value: 'odds' },
  { label: '即时比分', value: 'live_score' },
  { label: '球队资料', value: 'team' },
  { label: '球员伤停', value: 'player_injury' },
  { label: '历史战绩', value: 'history' },
  { label: '新闻情报', value: 'news' }
]

const authTypes = [
  { label: '无需认证', value: 'none' },
  { label: 'Bearer Token', value: 'bearer' },
  { label: 'API Key Header', value: 'api_key_header' },
  { label: 'API Key Query', value: 'api_key_query' },
  { label: 'Basic Auth', value: 'basic' }
]

const items = ref<DataSource[]>([])
const loading = ref(false)
const saving = ref(false)
const testingId = ref<number | null>(null)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  name: '',
  sourceType: 'match_schedule',
  apiUrl: '',
  apiKey: '',
  authType: 'none',
  requestMethod: 'GET',
  headersJson: '',
  paramsJson: '',
  rateLimitPerMinute: 60,
  priority: 100,
  enabled: true,
  remark: ''
})

const enabledCount = computed(() => items.value.filter((item) => item.status === 1).length)
const sourceTypeCount = computed(() => new Set(items.value.map((item) => item.sourceType)).size)
const rateLimitTotal = computed(() => items.value.reduce((sum, item) => sum + item.rateLimitPerMinute, 0))

onMounted(load)

async function load() {
  loading.value = true
  try {
    items.value = await api.get<DataSource[]>('/admin/data-sources')
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    name: '',
    sourceType: 'match_schedule',
    apiUrl: '',
    apiKey: '',
    authType: 'none',
    requestMethod: 'GET',
    headersJson: '',
    paramsJson: '',
    rateLimitPerMinute: 60,
    priority: 100,
    enabled: true,
    remark: ''
  })
  dialogVisible.value = true
}

function openEdit(row: DataSource) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    sourceType: row.sourceType,
    apiUrl: row.apiUrl || '',
    apiKey: '',
    authType: row.authType,
    requestMethod: row.requestMethod,
    headersJson: row.headersJson || '',
    paramsJson: row.paramsJson || '',
    rateLimitPerMinute: row.rateLimitPerMinute,
    priority: row.priority,
    enabled: row.status === 1,
    remark: row.remark || ''
  })
  dialogVisible.value = true
}

async function save() {
  if (!validateJson(form.headersJson, '请求头 JSON') || !validateJson(form.paramsJson, '查询参数 JSON')) return
  saving.value = true
  const payload = { ...form, status: form.enabled ? 1 : 0 }
  try {
    if (editingId.value) await api.put(`/admin/data-sources/${editingId.value}`, payload)
    else await api.post('/admin/data-sources', payload)
    ElMessage.success('已保存')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function toggle(row: DataSource) {
  await api.patch(`/admin/data-sources/${row.id}/status`, { status: row.status === 1 ? 0 : 1 })
  load()
}

async function testConnection(row: DataSource) {
  testingId.value = row.id
  try {
    const result = await api.post<ConnectionTestResult>(`/admin/data-sources/${row.id}/test`)
    if (result.success) ElMessage.success(`连通正常，耗时 ${result.latencyMs}ms`)
    else ElMessage.warning(`连通失败：${result.message}`)
  } finally {
    testingId.value = null
  }
}

function typeLabel(value: string) {
  return sourceTypes.find((item) => item.value === value)?.label || value
}

function authLabel(value: string) {
  return authTypes.find((item) => item.value === value)?.label || value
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
.data-source-page :deep(.el-tag) {
  border-radius: 999px;
  font-weight: 760;
}

.intake-card:nth-child(1)::after {
  border-color: rgba(17, 91, 58, 0.24);
}

.intake-card:nth-child(2)::after {
  border-color: rgba(191, 215, 93, 0.42);
}

.intake-card:nth-child(3)::after {
  border-color: rgba(61, 116, 155, 0.28);
}

.intake-card:nth-child(4)::after {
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
