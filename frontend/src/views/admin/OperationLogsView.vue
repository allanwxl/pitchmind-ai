<template>
  <section class="page operation-log-page">
    <div class="page-header">
      <div>
        <p class="page-kicker">Audit Trail</p>
        <h1 class="page-title">操作日志</h1>
        <p class="page-subtitle">追踪登录、配置变更、报告审核和赛事维护操作，为排障、复盘和权限治理留下清晰证据。</p>
      </div>
      <el-button :icon="RefreshCw" @click="load">刷新</el-button>
    </div>

    <div class="summary-grid">
      <div class="summary-card">
        <span>日志总量</span>
        <strong>{{ page.total }}</strong>
        <small>当前筛选命中记录</small>
      </div>
      <div class="summary-card">
        <span>当前页成功</span>
        <strong>{{ successCount }}</strong>
        <small>业务动作正常完成</small>
      </div>
      <div class="summary-card">
        <span>当前页失败</span>
        <strong>{{ failureCount }}</strong>
        <small>失败原因可在详情查看</small>
      </div>
      <div class="summary-card">
        <span>模块覆盖</span>
        <strong>{{ moduleCount }}</strong>
        <small>当前页涉及模块</small>
      </div>
    </div>

    <div class="toolbar audit-toolbar">
      <el-select v-model="query.module" clearable placeholder="模块" @change="resetAndLoad">
        <el-option v-for="item in modules" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-select v-model="query.action" clearable placeholder="动作" @change="resetAndLoad">
        <el-option v-for="item in actions" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-select v-model="query.success" clearable placeholder="状态" @change="resetAndLoad">
        <el-option label="成功" :value="1" />
        <el-option label="失败" :value="0" />
      </el-select>
      <el-input-number v-model="query.operatorId" placeholder="操作人 ID" :min="1" @change="resetAndLoad" />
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
        <el-table-column label="操作人" width="140">
          <template #default="{ row }">{{ row.operatorName || row.operatorId || '-' }}</template>
        </el-table-column>
        <el-table-column label="模块" width="128">
          <template #default="{ row }">
            <el-tag effect="plain">{{ moduleLabel(row.module) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="动作" width="132">
          <template #default="{ row }">{{ actionLabel(row.action) }}</template>
        </el-table-column>
        <el-table-column label="目标" min-width="150">
          <template #default="{ row }">
            <span class="mono-text">{{ row.targetType || '-' }}{{ row.targetId ? ` #${row.targetId}` : '' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="summary" label="摘要" min-width="180" show-overflow-tooltip />
        <el-table-column label="结果" width="92">
          <template #default="{ row }">
            <span :class="['status-pill', row.success === 1 ? '' : 'is-risk']">{{ row.success === 1 ? '成功' : '失败' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="traceId" label="TraceId" min-width="180" show-overflow-tooltip />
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
          @change="load"
        />
      </div>
    </div>

    <el-dialog v-model="detailVisible" title="操作日志详情" width="860px" append-to-body align-center>
      <div v-if="activeLog" class="detail-grid">
        <div><span>操作人</span><strong>{{ activeLog.operatorName || activeLog.operatorId || '-' }}</strong></div>
        <div><span>模块</span><strong>{{ moduleLabel(activeLog.module) }}</strong></div>
        <div><span>动作</span><strong>{{ actionLabel(activeLog.action) }}</strong></div>
        <div><span>结果</span><strong>{{ activeLog.success === 1 ? '成功' : '失败' }}</strong></div>
        <div><span>目标</span><strong>{{ activeLog.targetType || '-' }}{{ activeLog.targetId ? ` #${activeLog.targetId}` : '' }}</strong></div>
        <div><span>IP</span><strong>{{ activeLog.ipAddress || '-' }}</strong></div>
        <div class="full"><span>TraceId</span><strong class="mono-text">{{ activeLog.traceId || '-' }}</strong></div>
        <div class="full"><span>User-Agent</span><strong>{{ activeLog.userAgent || '-' }}</strong></div>
        <div v-if="activeLog.errorMessage" class="full risk-note">{{ activeLog.errorMessage }}</div>
        <div class="full">
          <span>变更前</span>
          <pre>{{ activeLog.beforeJson || '未记录变更前快照' }}</pre>
        </div>
        <div class="full">
          <span>变更后</span>
          <pre>{{ activeLog.afterJson || '未记录变更后快照' }}</pre>
        </div>
      </div>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { Eye, RefreshCw, Search } from 'lucide-vue-next'
import { api, type PageResult } from '../../utils/api'
import type { OperationLog } from '../../types'

const modules = [
  { label: '登录认证', value: 'auth' },
  { label: 'AI 服务商', value: 'ai_provider' },
  { label: '搜索服务商', value: 'search_provider' },
  { label: '数据源', value: 'data_source' },
  { label: '智能体', value: 'ai_agent' },
  { label: '分析模板', value: 'analysis_template' },
  { label: '比赛', value: 'match' },
  { label: '赔率', value: 'match_odds' },
  { label: '报告', value: 'report' }
]

const actions = [
  { label: '新增', value: 'create' },
  { label: '修改', value: 'update' },
  { label: '启停', value: 'status' },
  { label: '删除', value: 'delete' },
  { label: '设为默认', value: 'set_default' },
  { label: '生成报告', value: 'generate' },
  { label: '发布', value: 'publish' },
  { label: '驳回', value: 'reject' },
  { label: '登录成功', value: 'login_success' },
  { label: '登录失败', value: 'login_failed' }
]

const loading = ref(false)
const detailVisible = ref(false)
const activeLog = ref<OperationLog | null>(null)
const timeRange = ref<[string, string] | null>(null)
const query = reactive({
  page: 1,
  pageSize: 20,
  module: '',
  action: '',
  success: undefined as number | undefined,
  operatorId: undefined as number | undefined
})
const page = reactive<PageResult<OperationLog>>({ items: [], page: 1, pageSize: 20, total: 0 })

const successCount = computed(() => page.items.filter((item) => item.success === 1).length)
const failureCount = computed(() => page.items.filter((item) => item.success !== 1).length)
const moduleCount = computed(() => new Set(page.items.map((item) => item.module)).size)

onMounted(load)

async function load() {
  loading.value = true
  try {
    const data = await api.get<PageResult<OperationLog>>('/admin/logs/operations', {
      params: {
        ...query,
        module: query.module || undefined,
        action: query.action || undefined,
        startTime: timeRange.value?.[0],
        endTime: timeRange.value?.[1]
      }
    })
    Object.assign(page, data)
  } finally {
    loading.value = false
  }
}

function resetAndLoad() {
  query.page = 1
  load()
}

async function openDetail(row: OperationLog) {
  activeLog.value = await api.get<OperationLog>(`/admin/logs/operations/${row.id}`)
  detailVisible.value = true
}

function moduleLabel(value: string) {
  return modules.find((item) => item.value === value)?.label || value
}

function actionLabel(value: string) {
  return actions.find((item) => item.value === value)?.label || value
}
</script>

<style scoped>
.audit-toolbar :deep(.el-select) {
  width: 148px;
}

.audit-toolbar :deep(.el-date-editor) {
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

.detail-grid pre {
  margin: 8px 0 0;
  white-space: pre-wrap;
  word-break: break-word;
  color: #2a3a31;
}

.operation-log-page :deep(.el-tag) {
  border-radius: 999px;
  font-weight: 760;
}
</style>
