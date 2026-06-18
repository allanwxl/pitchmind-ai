<template>
  <section class="page">
    <div class="page-header">
      <div>
        <p class="page-kicker">外部情报</p>
        <h1 class="page-title">搜索服务商</h1>
        <p class="page-subtitle">配置新闻、网页、体育数据等联网搜索源，为后续自动采集和赛前情报汇总预留入口。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增搜索源</el-button>
    </div>

    <div class="summary-grid">
      <div class="summary-card">
        <span>搜索源</span>
        <strong>{{ items.length }}</strong>
        <small>可配置多源优先级</small>
      </div>
      <div class="summary-card">
        <span>启用</span>
        <strong>{{ enabledCount }}</strong>
        <small>当前可用搜索源</small>
      </div>
      <div class="summary-card">
        <span>每日额度</span>
        <strong>{{ dailyLimitTotal }}</strong>
        <small>当前页配置合计</small>
      </div>
      <div class="summary-card">
        <span>密钥状态</span>
        <strong>Masked</strong>
        <small>API Key 已脱敏展示</small>
      </div>
    </div>

    <div class="data-panel">
      <el-table :data="items" v-loading="loading">
        <el-table-column prop="name" label="名称" min-width="140" />
        <el-table-column prop="providerType" label="类型" width="120" />
        <el-table-column prop="apiUrl" label="API 地址" min-width="260" show-overflow-tooltip />
        <el-table-column prop="dailyLimit" label="每日限额" width="110" />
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑搜索服务商' : '新增搜索服务商'" width="680px" append-to-body align-center>
      <el-form label-position="top">
        <div class="dialog-grid">
          <el-form-item label="服务商名称"><el-input v-model="form.name" /></el-form-item>
          <el-form-item label="搜索类型">
            <el-select v-model="form.providerType">
              <el-option label="新闻" value="news" />
              <el-option label="网页" value="web" />
              <el-option label="体育数据" value="sports" />
              <el-option label="自定义" value="custom" />
            </el-select>
          </el-form-item>
          <el-form-item class="full" label="API 地址"><el-input v-model="form.apiUrl" /></el-form-item>
          <el-form-item label="API Key"><el-input v-model="form.apiKey" show-password placeholder="留空则不修改" /></el-form-item>
          <el-form-item label="状态"><el-switch v-model="form.enabled" /></el-form-item>
          <el-form-item label="每日限额"><el-input-number v-model="form.dailyLimit" :min="0" /></el-form-item>
          <el-form-item label="优先级"><el-input-number v-model="form.priority" /></el-form-item>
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
import type { ConnectionTestResult, SearchProvider } from '../../types'

const items = ref<SearchProvider[]>([])
const loading = ref(false)
const saving = ref(false)
const testingId = ref<number | null>(null)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  name: '',
  apiUrl: '',
  apiKey: '',
  providerType: 'news',
  dailyLimit: 100,
  priority: 100,
  enabled: true
})

const enabledCount = computed(() => items.value.filter((item) => item.status === 1).length)
const dailyLimitTotal = computed(() => items.value.reduce((sum, item) => sum + item.dailyLimit, 0))

onMounted(load)

async function load() {
  loading.value = true
  try {
    items.value = await api.get<SearchProvider[]>('/admin/search/providers')
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  Object.assign(form, { name: '', apiUrl: '', apiKey: '', providerType: 'news', dailyLimit: 100, priority: 100, enabled: true })
  dialogVisible.value = true
}

function openEdit(row: SearchProvider) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    apiUrl: row.apiUrl,
    apiKey: '',
    providerType: row.providerType,
    dailyLimit: row.dailyLimit,
    priority: row.priority,
    enabled: row.status === 1
  })
  dialogVisible.value = true
}

async function save() {
  saving.value = true
  const payload = { ...form, status: form.enabled ? 1 : 0 }
  try {
    if (editingId.value) await api.put(`/admin/search/providers/${editingId.value}`, payload)
    else await api.post('/admin/search/providers', payload)
    ElMessage.success('已保存')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function toggle(row: SearchProvider) {
  await api.patch(`/admin/search/providers/${row.id}/status`, { status: row.status === 1 ? 0 : 1 })
  load()
}

async function testConnection(row: SearchProvider) {
  testingId.value = row.id
  try {
    const result = await api.post<ConnectionTestResult>(`/admin/search/providers/${row.id}/test`)
    if (result.success) ElMessage.success(`连通正常，耗时 ${result.latencyMs}ms`)
    else ElMessage.warning(`连通失败：${result.message}`)
  } finally {
    testingId.value = null
  }
}
</script>
