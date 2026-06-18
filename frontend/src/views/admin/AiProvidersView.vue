<template>
  <section class="page">
    <div class="page-header">
      <div>
        <p class="page-kicker">模型路由</p>
        <h1 class="page-title">AI 服务商</h1>
        <p class="page-subtitle">统一维护 OpenAI Compatible 模型调用参数，智能体会按绑定服务商执行。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增服务商</el-button>
    </div>

    <div class="summary-grid">
      <div class="summary-card">
        <span>服务商</span>
        <strong>{{ items.length }}</strong>
        <small>已配置模型入口</small>
      </div>
      <div class="summary-card">
        <span>启用</span>
        <strong>{{ enabledCount }}</strong>
        <small>可被智能体调用</small>
      </div>
      <div class="summary-card">
        <span>最高优先级</span>
        <strong>{{ topPriority }}</strong>
        <small>数值越低越靠前</small>
      </div>
      <div class="summary-card">
        <span>密钥状态</span>
        <strong>Masked</strong>
        <small>前端仅展示脱敏信息</small>
      </div>
    </div>

    <div class="data-panel">
      <el-table :data="items" v-loading="loading">
        <el-table-column prop="name" label="名称" min-width="140" />
        <el-table-column prop="modelName" label="模型" min-width="160" />
        <el-table-column prop="apiBaseUrl" label="API 地址" min-width="240" show-overflow-tooltip />
        <el-table-column prop="temperature" label="温度" width="90" />
        <el-table-column prop="maxTokens" label="Token" width="100" />
        <el-table-column prop="priority" label="优先级" width="90" />
        <el-table-column label="密钥轮换" min-width="170">
          <template #default="{ row }">{{ row.keyRotatedAt || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 1" @change="toggle(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="178" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Wifi" :loading="testingId === row.id" @click="testConnection(row)">测试</el-button>
            <el-button link type="primary" :icon="Pencil" @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑 AI 服务商' : '新增 AI 服务商'" width="720px" append-to-body align-center>
      <el-form label-position="top">
        <div class="dialog-grid">
          <el-form-item label="服务商名称"><el-input v-model="form.name" /></el-form-item>
          <el-form-item label="模型名称"><el-input v-model="form.modelName" /></el-form-item>
          <el-form-item class="full" label="API 地址"><el-input v-model="form.apiBaseUrl" /></el-form-item>
          <el-form-item label="API Key"><el-input v-model="form.apiKey" show-password placeholder="留空则不修改" /></el-form-item>
          <el-form-item label="状态"><el-switch v-model="form.enabled" /></el-form-item>
          <el-form-item label="温度"><el-input-number v-model="form.temperature" :min="0" :max="2" :step="0.1" /></el-form-item>
          <el-form-item label="最大 Token"><el-input-number v-model="form.maxTokens" :min="1" /></el-form-item>
          <el-form-item label="超时秒数"><el-input-number v-model="form.timeoutSeconds" :min="1" /></el-form-item>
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
import type { AiProvider, ConnectionTestResult } from '../../types'

const items = ref<AiProvider[]>([])
const loading = ref(false)
const saving = ref(false)
const testingId = ref<number | null>(null)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  name: '',
  apiBaseUrl: '',
  apiKey: '',
  modelName: '',
  temperature: 0.7,
  maxTokens: 4096,
  timeoutSeconds: 60,
  priority: 100,
  enabled: true
})

const enabledCount = computed(() => items.value.filter((item) => item.status === 1).length)
const topPriority = computed(() => items.value.length ? Math.min(...items.value.map((item) => item.priority)) : '-')

onMounted(load)

async function load() {
  loading.value = true
  try {
    items.value = await api.get<AiProvider[]>('/admin/ai/providers')
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    name: '',
    apiBaseUrl: '',
    apiKey: '',
    modelName: '',
    temperature: 0.7,
    maxTokens: 4096,
    timeoutSeconds: 60,
    priority: 100,
    enabled: true
  })
  dialogVisible.value = true
}

function openEdit(row: AiProvider) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    apiBaseUrl: row.apiBaseUrl,
    apiKey: '',
    modelName: row.modelName,
    temperature: Number(row.temperature),
    maxTokens: row.maxTokens,
    timeoutSeconds: row.timeoutSeconds,
    priority: row.priority,
    enabled: row.status === 1
  })
  dialogVisible.value = true
}

async function save() {
  saving.value = true
  const payload = {
    ...form,
    status: form.enabled ? 1 : 0
  }
  try {
    if (editingId.value) {
      await api.put(`/admin/ai/providers/${editingId.value}`, payload)
    } else {
      await api.post('/admin/ai/providers', payload)
    }
    ElMessage.success('已保存')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function toggle(row: AiProvider) {
  await api.patch(`/admin/ai/providers/${row.id}/status`, { status: row.status === 1 ? 0 : 1 })
  load()
}

async function testConnection(row: AiProvider) {
  testingId.value = row.id
  try {
    const result = await api.post<ConnectionTestResult>(`/admin/ai/providers/${row.id}/test`)
    if (result.success) ElMessage.success(`连通正常，耗时 ${result.latencyMs}ms`)
    else ElMessage.warning(`连通失败：${result.message}`)
  } finally {
    testingId.value = null
  }
}
</script>
