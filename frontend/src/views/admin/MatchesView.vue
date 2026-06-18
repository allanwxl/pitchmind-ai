<template>
  <section class="page">
    <div class="page-header">
      <div>
        <p class="page-kicker">赛事数据</p>
        <h1 class="page-title">比赛与赔率</h1>
        <p class="page-subtitle">集中维护赛程、比分和赔率快照。列表用于运营录入，赔率弹窗用于沉淀时间序列。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openMatchCreate">新增比赛</el-button>
    </div>

    <div class="summary-grid">
      <div class="summary-card">
        <span>当前筛选比赛</span>
        <strong>{{ page.total }}</strong>
        <small>按日期、赛事和状态过滤</small>
      </div>
      <div class="summary-card">
        <span>未开始</span>
        <strong>{{ statusCount.scheduled }}</strong>
        <small>适合补充赛前赔率</small>
      </div>
      <div class="summary-card">
        <span>已结束</span>
        <strong>{{ statusCount.finished }}</strong>
        <small>后续可进入命中统计</small>
      </div>
      <div class="summary-card">
        <span>赔率入口</span>
        <strong>{{ page.items.length }}</strong>
        <small>每场比赛独立维护快照</small>
      </div>
    </div>

    <div class="toolbar">
      <el-date-picker v-model="query.date" type="date" value-format="YYYY-MM-DD" placeholder="比赛日期" />
      <el-input v-model="query.leagueName" placeholder="赛事名称" clearable style="width: 180px" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 150px">
        <el-option label="未开始" value="scheduled" />
        <el-option label="进行中" value="live" />
        <el-option label="已结束" value="finished" />
        <el-option label="取消" value="cancelled" />
      </el-select>
      <el-button :icon="Search" @click="load">筛选</el-button>
    </div>

    <div class="data-panel">
      <el-table :data="page.items" v-loading="loading">
        <el-table-column label="比赛" min-width="360">
          <template #default="{ row }">
            <div class="match-cell">
              <div class="league-line">
                <span class="status-pill">{{ row.leagueName }}</span>
                <span class="muted">{{ row.matchTime }}</span>
              </div>
              <div class="team-line">
                <strong>{{ row.homeTeam }}</strong>
                <em>vs</em>
                <strong>{{ row.awayTeam }}</strong>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="比分" width="90">
          <template #default="{ row }">{{ row.homeScore ?? '-' }} : {{ row.awayScore ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <span :class="['status-pill', row.status === 'cancelled' ? 'is-off' : '']">{{ statusLabel(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Pencil" @click="openMatchEdit(row)">编辑</el-button>
            <el-button link type="success" :icon="Goal" @click="openResult(row)">赛果</el-button>
            <el-button link type="primary" :icon="LineChart" @click="openOdds(row)">赔率</el-button>
            <el-button link type="danger" :icon="Trash2" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="matchDialog" :title="editingMatchId ? '编辑比赛' : '新增比赛'" width="760px" append-to-body align-center>
      <el-form label-position="top">
        <div class="dialog-grid">
          <el-form-item label="赛事"><el-input v-model="matchForm.leagueName" /></el-form-item>
          <el-form-item label="赛季"><el-input v-model="matchForm.season" /></el-form-item>
          <el-form-item label="比赛时间"><el-date-picker v-model="matchForm.matchTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" /></el-form-item>
          <el-form-item label="状态">
            <el-select v-model="matchForm.status">
              <el-option label="未开始" value="scheduled" />
              <el-option label="进行中" value="live" />
              <el-option label="已结束" value="finished" />
              <el-option label="取消" value="cancelled" />
            </el-select>
          </el-form-item>
          <el-form-item label="主队">
            <el-select v-model="matchForm.homeTeamId" clearable filterable placeholder="可选择球队资料" @change="syncTeamName('home')">
              <el-option v-for="team in teams" :key="team.id" :label="teamLabel(team)" :value="team.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="客队">
            <el-select v-model="matchForm.awayTeamId" clearable filterable placeholder="可选择球队资料" @change="syncTeamName('away')">
              <el-option v-for="team in teams" :key="team.id" :label="teamLabel(team)" :value="team.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="主队名称"><el-input v-model="matchForm.homeTeam" /></el-form-item>
          <el-form-item label="客队名称"><el-input v-model="matchForm.awayTeam" /></el-form-item>
          <el-form-item label="主队比分"><el-input-number v-model="matchForm.homeScore" :min="0" /></el-form-item>
          <el-form-item label="客队比分"><el-input-number v-model="matchForm.awayScore" :min="0" /></el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="matchDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveMatch">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="resultDialog" title="录入比赛赛果" width="520px" append-to-body align-center>
      <el-form label-position="top">
        <el-form-item label="主队比分"><el-input-number v-model="resultForm.homeScore" :min="0" /></el-form-item>
        <el-form-item label="客队比分"><el-input-number v-model="resultForm.awayScore" :min="0" /></el-form-item>
        <el-form-item label="赛果来源">
          <el-select v-model="resultForm.source">
            <el-option label="手工录入" value="manual" />
            <el-option label="采集任务" value="crawler" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resultDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingResult" @click="saveResult">保存赛果</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="oddsDialog" title="赔率快照" width="900px" append-to-body align-center>
      <div class="toolbar">
        <el-select v-model="oddsForm.oddsType" style="width: 150px">
          <el-option label="胜平负" value="win_draw_win" />
          <el-option label="让球" value="handicap" />
          <el-option label="大小球" value="over_under" />
        </el-select>
        <el-input v-model="oddsForm.marketName" placeholder="盘口名" style="width: 120px" />
        <el-input-number v-model="oddsForm.homeWin" :precision="3" placeholder="主胜" />
        <el-input-number v-model="oddsForm.draw" :precision="3" placeholder="平" />
        <el-input-number v-model="oddsForm.awayWin" :precision="3" placeholder="客胜" />
        <el-input-number v-model="oddsForm.homeLine" :precision="2" placeholder="主队线" />
        <el-input-number v-model="oddsForm.awayLine" :precision="2" placeholder="客队线" />
        <el-input-number v-model="oddsForm.handicap" :precision="2" placeholder="让球" />
        <el-input-number v-model="oddsForm.overUnderLine" :precision="2" placeholder="大小球" />
        <el-input-number v-model="oddsForm.overOdds" :precision="3" placeholder="大球" />
        <el-input-number v-model="oddsForm.underOdds" :precision="3" placeholder="小球" />
        <el-input v-model="oddsForm.source" placeholder="来源" style="width: 120px" />
        <el-select v-model="oddsForm.changeDirection" clearable placeholder="变化" style="width: 120px">
          <el-option label="上升" value="up" />
          <el-option label="下降" value="down" />
          <el-option label="持平" value="flat" />
        </el-select>
        <el-button type="primary" :icon="Plus" @click="saveOdds">录入</el-button>
      </div>
      <div class="odds-summary">
        <div>
          <span>快照数</span>
          <strong>{{ oddsHistory.length }}</strong>
        </div>
        <div>
          <span>最新采集</span>
          <strong>{{ oddsHistory.at(-1)?.collectTime || '-' }}</strong>
        </div>
      </div>
      <el-table :data="oddsHistory" v-loading="oddsLoading">
        <el-table-column prop="collectTime" label="时间" min-width="170" />
        <el-table-column prop="oddsType" label="类型" width="120" />
        <el-table-column prop="marketName" label="盘口" width="110" />
        <el-table-column prop="homeWin" label="主胜" width="90" />
        <el-table-column prop="draw" label="平" width="90" />
        <el-table-column prop="awayWin" label="客胜" width="90" />
        <el-table-column prop="homeLine" label="主线" width="90" />
        <el-table-column prop="awayLine" label="客线" width="90" />
        <el-table-column prop="handicap" label="让球" width="90" />
        <el-table-column prop="overUnderLine" label="大小球" width="90" />
        <el-table-column prop="overOdds" label="大球" width="90" />
        <el-table-column prop="underOdds" label="小球" width="90" />
        <el-table-column prop="source" label="来源" min-width="110" />
        <el-table-column prop="changeDirection" label="变化" width="90" />
      </el-table>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { LineChart, Goal, Pencil, Plus, Search, Trash2 } from 'lucide-vue-next'
import { api, type PageResult } from '../../utils/api'
import type { MatchItem, MatchOdds, Team } from '../../types'

const loading = ref(false)
const saving = ref(false)
const savingResult = ref(false)
const matchDialog = ref(false)
const oddsDialog = ref(false)
const resultDialog = ref(false)
const editingMatchId = ref<number | null>(null)
const activeMatchId = ref<number | null>(null)
const oddsHistory = ref<MatchOdds[]>([])
const teams = ref<Team[]>([])
const oddsLoading = ref(false)
const query = reactive({ page: 1, pageSize: 20, date: '', leagueName: '', status: '' })
const page = reactive<PageResult<MatchItem>>({ items: [], page: 1, pageSize: 20, total: 0 })
const matchForm = reactive({
  leagueName: '',
  leagueId: undefined as number | undefined,
  season: '',
  matchTime: '',
  homeTeamId: undefined as number | undefined,
  awayTeamId: undefined as number | undefined,
  homeTeam: '',
  awayTeam: '',
  status: 'scheduled',
  homeScore: undefined as number | undefined,
  awayScore: undefined as number | undefined
})
const oddsForm = reactive({
  oddsType: 'win_draw_win',
  marketName: '',
  homeWin: undefined as number | undefined,
  draw: undefined as number | undefined,
  awayWin: undefined as number | undefined,
  homeLine: undefined as number | undefined,
  awayLine: undefined as number | undefined,
  handicap: undefined as number | undefined,
  overUnderLine: undefined as number | undefined,
  overOdds: undefined as number | undefined,
  underOdds: undefined as number | undefined,
  source: 'manual'
  ,
  changeDirection: ''
})

const resultForm = reactive({ homeScore: undefined as number | undefined, awayScore: undefined as number | undefined, source: 'manual' })

const statusCount = computed(() => ({
  scheduled: page.items.filter((item) => item.status === 'scheduled').length,
  finished: page.items.filter((item) => item.status === 'finished').length
}))

onMounted(async () => {
  await loadTeams()
  await load()
})

async function loadTeams() {
  teams.value = await api.get<Team[]>('/admin/match-data/teams/options')
}

async function load() {
  loading.value = true
  try {
    const data = await api.get<PageResult<MatchItem>>('/admin/matches', { params: query })
    Object.assign(page, data)
  } finally {
    loading.value = false
  }
}

function openMatchCreate() {
  editingMatchId.value = null
  Object.assign(matchForm, { leagueName: '', leagueId: undefined, season: '', matchTime: '', homeTeamId: undefined, awayTeamId: undefined, homeTeam: '', awayTeam: '', status: 'scheduled', homeScore: undefined, awayScore: undefined })
  matchDialog.value = true
}

function openMatchEdit(row: MatchItem) {
  editingMatchId.value = row.id
  Object.assign(matchForm, {
    leagueName: row.leagueName,
    leagueId: row.leagueId,
    season: row.season || '',
    matchTime: row.matchTime,
    homeTeamId: row.homeTeamId,
    awayTeamId: row.awayTeamId,
    homeTeam: row.homeTeam,
    awayTeam: row.awayTeam,
    status: row.status,
    homeScore: row.homeScore,
    awayScore: row.awayScore
  })
  matchDialog.value = true
}

async function saveMatch() {
  saving.value = true
  try {
    if (editingMatchId.value) await api.put(`/admin/matches/${editingMatchId.value}`, matchForm)
    else await api.post('/admin/matches', matchForm)
    ElMessage.success('比赛已保存')
    matchDialog.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row: MatchItem) {
  await ElMessageBox.confirm(`确认删除 ${row.homeTeam} vs ${row.awayTeam}？`, '删除比赛')
  await api.delete(`/admin/matches/${row.id}`)
  ElMessage.success('已删除')
  load()
}

function openOdds(row: MatchItem) {
  activeMatchId.value = row.id
  oddsDialog.value = true
  loadOdds()
}

async function loadOdds() {
  if (!activeMatchId.value) return
  oddsLoading.value = true
  try {
    oddsHistory.value = await api.get<MatchOdds[]>(`/admin/matches/${activeMatchId.value}/odds`)
  } finally {
    oddsLoading.value = false
  }
}

async function saveOdds() {
  if (!activeMatchId.value) return
  await api.post(`/admin/matches/${activeMatchId.value}/odds`, {
    ...oddsForm,
    collectTime: new Date().toISOString().slice(0, 19)
  })
  ElMessage.success('赔率已录入')
  loadOdds()
}

function openResult(row: MatchItem) {
  activeMatchId.value = row.id
  resultForm.homeScore = row.homeScore ?? 0
  resultForm.awayScore = row.awayScore ?? 0
  resultForm.source = 'manual'
  resultDialog.value = true
}

async function saveResult() {
  if (!activeMatchId.value) return
  if (resultForm.homeScore === undefined || resultForm.awayScore === undefined) {
    ElMessage.warning('请填写完整比分')
    return
  }
  savingResult.value = true
  try {
    await api.post(`/admin/matches/${activeMatchId.value}/result`, {
      homeScore: resultForm.homeScore,
      awayScore: resultForm.awayScore,
      source: resultForm.source
    })
    ElMessage.success('赛果已录入，已触发命中判定')
    resultDialog.value = false
    load()
  } finally {
    savingResult.value = false
  }
}

function syncTeamName(side: 'home' | 'away') {
  const teamId = side === 'home' ? matchForm.homeTeamId : matchForm.awayTeamId
  const team = teams.value.find((item) => item.id === teamId)
  if (!team) return
  if (side === 'home') matchForm.homeTeam = team.name
  else matchForm.awayTeam = team.name
}

function teamLabel(team: Team) {
  return `${team.name}${team.leagueName ? ` · ${team.leagueName}` : ''}`
}

function statusLabel(status: string) {
  const labels: Record<string, string> = {
    scheduled: '未开始',
    live: '进行中',
    finished: '已结束',
    cancelled: '取消'
  }
  return labels[status] || status
}
</script>

<style scoped>
.pager {
  display: flex;
  justify-content: flex-end;
  padding: 12px;
}

.match-cell {
  display: grid;
  gap: 8px;
  padding: 4px 0;
}

.league-line {
  display: flex;
  align-items: center;
  gap: 10px;
}

.team-line {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
}

.team-line em {
  color: var(--muted);
  font-style: normal;
  font-size: 12px;
  font-weight: 800;
  text-transform: uppercase;
}

.odds-summary {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  margin: 12px 0;
}

.odds-summary div {
  padding: 12px;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  background: var(--panel-soft);
}

.odds-summary span,
.odds-summary strong {
  display: block;
}

.odds-summary span {
  color: var(--muted);
  font-size: 12px;
}

.odds-summary strong {
  margin-top: 4px;
}
</style>
