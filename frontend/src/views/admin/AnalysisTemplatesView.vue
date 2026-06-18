<template>
  <section class="page template-page">
    <div class="page-header">
      <div>
        <p class="page-kicker">Prompt Studio</p>
        <h1 class="page-title">分析模板</h1>
        <p class="page-subtitle">沉淀报告结构、Prompt 片段和合规提示，让后续 AI 报告生成具备可配置的表达骨架。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增模板</el-button>
    </div>

    <div class="summary-grid">
      <div class="summary-card">
        <span>模板总数</span>
        <strong>{{ items.length }}</strong>
        <small>报告、Prompt、合规片段</small>
      </div>
      <div class="summary-card">
        <span>启用</span>
        <strong>{{ enabledCount }}</strong>
        <small>可被后续流程选用</small>
      </div>
      <div class="summary-card">
        <span>默认模板</span>
        <strong>{{ defaultCount }}</strong>
        <small>按类型和场景唯一</small>
      </div>
      <div class="summary-card">
        <span>场景覆盖</span>
        <strong>{{ sceneCount }}</strong>
        <small>赛前、即时、复盘等</small>
      </div>
    </div>

    <div class="toolbar">
      <el-select v-model="filters.templateType" clearable placeholder="模板类型" @change="load">
        <el-option v-for="item in templateTypes" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-select v-model="filters.scene" clearable placeholder="使用场景" @change="load">
        <el-option v-for="item in scenes" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-select v-model="filters.status" clearable placeholder="状态" @change="load">
        <el-option label="启用" :value="1" />
        <el-option label="停用" :value="0" />
      </el-select>
      <el-button :icon="RefreshCw" @click="load">刷新</el-button>
    </div>

    <div class="data-panel">
      <el-table :data="items" v-loading="loading" row-key="id">
        <el-table-column prop="name" label="名称" min-width="150" />
        <el-table-column label="类型" width="116">
          <template #default="{ row }">
            <el-tag effect="plain">{{ typeLabel(row.templateType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="场景" width="116">
          <template #default="{ row }">{{ sceneLabel(row.scene) }}</template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="outputFormat" label="输出" width="92" />
        <el-table-column prop="version" label="版本" width="80">
          <template #default="{ row }">v{{ row.version }}</template>
        </el-table-column>
        <el-table-column label="默认" width="88">
          <template #default="{ row }">
            <el-tag v-if="row.defaultFlag === 1" type="success" effect="dark">默认</el-tag>
            <el-button v-else link type="primary" @click="setDefault(row)">设为默认</el-button>
          </template>
        </el-table-column>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑分析模板' : '新增分析模板'" width="920px" append-to-body align-center>
      <el-form label-position="top">
        <div class="dialog-grid">
          <el-form-item label="模板名称"><el-input v-model="form.name" placeholder="例如 赛前综合报告模板" /></el-form-item>
          <el-form-item label="模板类型">
            <el-select v-model="form.templateType">
              <el-option v-for="item in templateTypes" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="使用场景">
            <el-select v-model="form.scene">
              <el-option v-for="item in scenes" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="输出格式">
            <el-select v-model="form.outputFormat">
              <el-option label="Markdown" value="markdown" />
              <el-option label="JSON" value="json" />
            </el-select>
          </el-form-item>
          <el-form-item class="full" label="展示标题"><el-input v-model="form.title" placeholder="AI 赛前分析报告" /></el-form-item>
          <el-form-item class="full" label="模板正文">
            <el-input v-model="form.content" type="textarea" :rows="12" placeholder="可使用 {{match}}、{{odds}}、{{news}} 等变量占位" />
          </el-form-item>
          <el-form-item class="full" label="变量 JSON">
            <el-input v-model="form.variablesJson" type="textarea" :rows="5" placeholder='{"match": "比赛基础信息", "odds": "赔率历史"}' />
          </el-form-item>
          <el-form-item label="版本号"><el-input-number v-model="form.version" :min="1" /></el-form-item>
          <el-form-item label="默认模板"><el-switch v-model="form.defaultFlag" /></el-form-item>
          <el-form-item label="状态"><el-switch v-model="form.enabled" /></el-form-item>
          <el-form-item class="full" label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="记录适用赛事、维护人或模板策略" />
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
import { Pencil, Plus, RefreshCw } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { api } from '../../utils/api'
import type { AnalysisTemplate } from '../../types'

const templateTypes = [
  { label: '报告结构', value: 'report' },
  { label: 'Prompt 片段', value: 'prompt' },
  { label: '合规规则', value: 'compliance' },
  { label: '系统提示', value: 'system' }
]

const scenes = [
  { label: '赛前分析', value: 'pre_match' },
  { label: '即时分析', value: 'live' },
  { label: '赛后复盘', value: 'review' },
  { label: '通用', value: 'general' }
]

const items = ref<AnalysisTemplate[]>([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const filters = reactive({
  templateType: '',
  scene: '',
  status: undefined as number | undefined
})
const form = reactive({
  name: '',
  templateType: 'report',
  scene: 'pre_match',
  title: '',
  content: '',
  variablesJson: '',
  outputFormat: 'markdown',
  version: 1,
  defaultFlag: false,
  enabled: true,
  remark: ''
})

const enabledCount = computed(() => items.value.filter((item) => item.status === 1).length)
const defaultCount = computed(() => items.value.filter((item) => item.defaultFlag === 1).length)
const sceneCount = computed(() => new Set(items.value.map((item) => item.scene)).size)

onMounted(load)

async function load() {
  loading.value = true
  try {
    items.value = await api.get<AnalysisTemplate[]>('/admin/analysis/templates', {
      params: {
        templateType: filters.templateType || undefined,
        scene: filters.scene || undefined,
        status: filters.status
      }
    })
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    name: '',
    templateType: 'report',
    scene: 'pre_match',
    title: 'AI 赛前分析报告',
    content: defaultContent(),
    variablesJson: '{\n  "match": "比赛基础信息",\n  "odds": "赔率历史",\n  "news": "新闻与伤停"\n}',
    outputFormat: 'markdown',
    version: 1,
    defaultFlag: false,
    enabled: true,
    remark: ''
  })
  dialogVisible.value = true
}

function openEdit(row: AnalysisTemplate) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    templateType: row.templateType,
    scene: row.scene,
    title: row.title,
    content: row.content,
    variablesJson: row.variablesJson || '',
    outputFormat: row.outputFormat,
    version: row.version,
    defaultFlag: row.defaultFlag === 1,
    enabled: row.status === 1,
    remark: row.remark || ''
  })
  dialogVisible.value = true
}

async function save() {
  if (!validateJson(form.variablesJson, '变量 JSON')) return
  saving.value = true
  const payload = {
    ...form,
    defaultFlag: form.defaultFlag ? 1 : 0,
    status: form.enabled ? 1 : 0
  }
  try {
    if (editingId.value) await api.put(`/admin/analysis/templates/${editingId.value}`, payload)
    else await api.post('/admin/analysis/templates', payload)
    ElMessage.success('已保存')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function toggle(row: AnalysisTemplate) {
  await api.patch(`/admin/analysis/templates/${row.id}/status`, { status: row.status === 1 ? 0 : 1 })
  load()
}

async function setDefault(row: AnalysisTemplate) {
  if (row.status !== 1) {
    ElMessage.warning('停用模板不能设为默认')
    return
  }
  await api.patch(`/admin/analysis/templates/${row.id}/default`)
  ElMessage.success('已设为默认')
  load()
}

function typeLabel(value: string) {
  return templateTypes.find((item) => item.value === value)?.label || value
}

function sceneLabel(value: string) {
  return scenes.find((item) => item.value === value)?.label || value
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

function defaultContent() {
  return [
    '## 基础面分析',
    '{{match}}',
    '',
    '## 赔率变化分析',
    '{{odds}}',
    '',
    '## 新闻与伤停影响',
    '{{news}}',
    '',
    '## 综合结论',
    '请给出胜平负概率、比分倾向、信心指数和冷门风险，并保留理性风险提示。'
  ].join('\n')
}
</script>

<style scoped>
.template-page :deep(.el-tag) {
  border-radius: 999px;
  font-weight: 760;
}

.template-page :deep(.el-textarea__inner) {
  font-family: "Avenir Next", "PingFang SC", monospace;
  line-height: 1.6;
}

.toolbar :deep(.el-select) {
  width: 160px;
}

:deep(.el-dialog__body) {
  padding-top: 8px;
}
</style>
