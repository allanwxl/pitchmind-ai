<template>
  <section class="page">
    <div class="page-header">
      <div>
        <p class="page-kicker">多智能体流程</p>
        <h1 class="page-title">智能体</h1>
        <p class="page-subtitle">把基础面、赔率、新闻、风险控制等专家角色编排成可审计的分析链路。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增智能体</el-button>
    </div>

    <div class="summary-grid">
      <div class="summary-card">
        <span>智能体</span>
        <strong>{{ items.length }}</strong>
        <small>按执行顺序编排</small>
      </div>
      <div class="summary-card">
        <span>启用</span>
        <strong>{{ enabledCount }}</strong>
        <small>参与报告生成</small>
      </div>
      <div class="summary-card">
        <span>绑定模型</span>
        <strong>{{ providers.length }}</strong>
        <small>可选 AI Provider</small>
      </div>
      <div class="summary-card">
        <span>输出格式</span>
        <strong>{{ outputFormats }}</strong>
        <small>JSON / Markdown</small>
      </div>
    </div>

    <div class="data-panel">
      <el-table :data="items" v-loading="loading" row-key="id">
        <el-table-column prop="sortOrder" label="顺序" width="80" />
        <el-table-column prop="name" label="名称" min-width="160" />
        <el-table-column label="绑定模型" min-width="180">
          <template #default="{ row }">{{ providerName(row.providerId) }}</template>
        </el-table-column>
        <el-table-column prop="outputFormat" label="输出" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><el-switch :model-value="row.status === 1" @change="toggle(row)" /></template>
        </el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Pencil" @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑智能体' : '新增智能体'" width="860px" append-to-body align-center>
      <el-form label-position="top">
        <div class="dialog-grid">
          <el-form-item label="智能体名称"><el-input v-model="form.name" /></el-form-item>
          <el-form-item label="绑定 AI 服务商">
            <el-select v-model="form.providerId">
              <el-option v-for="provider in providers" :key="provider.id" :label="`${provider.name} / ${provider.modelName}`" :value="provider.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="输出格式">
            <el-select v-model="form.outputFormat">
              <el-option label="JSON" value="json" />
              <el-option label="Markdown" value="markdown" />
            </el-select>
          </el-form-item>
          <el-form-item label="执行顺序"><el-input-number v-model="form.sortOrder" /></el-form-item>
          <el-form-item label="状态"><el-switch v-model="form.enabled" /></el-form-item>
          <el-form-item class="full" label="系统提示词"><el-input v-model="form.systemPrompt" type="textarea" :rows="5" /></el-form-item>
          <el-form-item class="full" label="用户提示词模板">
            <el-input v-model="form.userPromptTemplate" type="textarea" :rows="7" />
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
import { Pencil, Plus } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { api } from '../../utils/api'
import type { AiAgent, AiProvider } from '../../types'

const items = ref<AiAgent[]>([])
const providers = ref<AiProvider[]>([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  name: '',
  providerId: undefined as number | undefined,
  systemPrompt: '你是足球赛事数据分析智能体，只提供概率分析、风险提示和数据依据，不构成投注建议。',
  userPromptTemplate: '比赛上下文：\n{{context}}\n\n前序智能体结论：\n{{previous_results}}\n\n请输出结构化分析。',
  outputFormat: 'markdown',
  sortOrder: 100,
  enabled: true
})

const enabledCount = computed(() => items.value.filter((item) => item.status === 1).length)
const outputFormats = computed(() => new Set(items.value.map((item) => item.outputFormat)).size || '-')

onMounted(() => {
  load()
  loadProviders()
})

async function load() {
  loading.value = true
  try {
    items.value = await api.get<AiAgent[]>('/admin/agents')
  } finally {
    loading.value = false
  }
}

async function loadProviders() {
  providers.value = await api.get<AiProvider[]>('/admin/ai/providers')
}

function providerName(id: number) {
  const provider = providers.value.find((item) => item.id === id)
  return provider ? `${provider.name} / ${provider.modelName}` : `#${id}`
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    name: '',
    providerId: providers.value[0]?.id,
    systemPrompt: '你是足球赛事数据分析智能体，只提供概率分析、风险提示和数据依据，不构成投注建议。',
    userPromptTemplate: '比赛上下文：\n{{context}}\n\n前序智能体结论：\n{{previous_results}}\n\n请输出结构化分析。',
    outputFormat: 'markdown',
    sortOrder: 100,
    enabled: true
  })
  dialogVisible.value = true
}

function openEdit(row: AiAgent) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    providerId: row.providerId,
    systemPrompt: row.systemPrompt,
    userPromptTemplate: row.userPromptTemplate,
    outputFormat: row.outputFormat,
    sortOrder: row.sortOrder,
    enabled: row.status === 1
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.providerId) {
    ElMessage.warning('请先选择 AI 服务商')
    return
  }
  saving.value = true
  const payload = { ...form, providerId: form.providerId, status: form.enabled ? 1 : 0 }
  try {
    if (editingId.value) await api.put(`/admin/agents/${editingId.value}`, payload)
    else await api.post('/admin/agents', payload)
    ElMessage.success('已保存')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function toggle(row: AiAgent) {
  await api.patch(`/admin/agents/${row.id}/status`, { status: row.status === 1 ? 0 : 1 })
  load()
}
</script>
