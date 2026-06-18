<template>
  <section class="page match-data-page">
    <div class="page-header">
      <div>
        <p class="page-kicker">Data Spine</p>
        <h1 class="page-title">赛事资料</h1>
        <p class="page-subtitle">维护联赛、球队、球员、新闻、伤停和历史数据，让比赛详情页具备完整分析依据。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增资料</el-button>
    </div>

    <div class="summary-grid">
      <div class="summary-card">
        <span>当前模块</span>
        <strong>{{ activeTitle }}</strong>
        <small>阶段 C 数据模型录入</small>
      </div>
      <div class="summary-card">
        <span>当前记录</span>
        <strong>{{ currentTotal }}</strong>
        <small>按筛选条件统计</small>
      </div>
      <div class="summary-card">
        <span>可选联赛</span>
        <strong>{{ leagues.length }}</strong>
        <small>用于球队和比赛关联</small>
      </div>
      <div class="summary-card">
        <span>可选球队</span>
        <strong>{{ teams.length }}</strong>
        <small>用于球员、伤停、战绩关联</small>
      </div>
    </div>

    <div class="modern-panel panel-pad">
      <el-tabs v-model="activeTab" @tab-change="loadActive">
        <el-tab-pane label="联赛" name="leagues" />
        <el-tab-pane label="球队" name="teams" />
        <el-tab-pane label="球员" name="players" />
        <el-tab-pane label="新闻" name="news" />
        <el-tab-pane label="伤停" name="injuries" />
        <el-tab-pane label="历史交锋" name="headToHead" />
        <el-tab-pane label="近期战绩" name="recentForms" />
      </el-tabs>

      <div class="toolbar data-toolbar">
        <el-input v-model="query.keyword" placeholder="关键词" clearable style="width: 210px" @keyup.enter="loadActive" />
        <el-input-number v-if="usesMatchFilter" v-model="query.matchId" :min="1" placeholder="比赛 ID" />
        <el-select v-if="usesTeamFilter" v-model="query.teamId" placeholder="球队" clearable filterable style="width: 220px">
          <el-option v-for="team in teams" :key="team.id" :label="teamLabel(team)" :value="team.id" />
        </el-select>
        <el-select v-if="activeTab === 'teams'" v-model="query.leagueId" placeholder="联赛" clearable filterable style="width: 220px">
          <el-option v-for="league in leagues" :key="league.id" :label="leagueLabel(league)" :value="league.id" />
        </el-select>
        <el-button :icon="Search" @click="loadActive">筛选</el-button>
      </div>

      <el-table v-if="activeTab === 'leagues'" :data="leaguePage.items" v-loading="loading">
        <el-table-column prop="name" label="赛事" min-width="160" />
        <el-table-column prop="country" label="国家" width="110" />
        <el-table-column prop="levelName" label="级别" width="110" />
        <el-table-column prop="season" label="赛季" width="110" />
        <el-table-column label="状态" width="90"><template #default="{ row }"><span :class="['status-pill', row.status !== 1 ? 'is-off' : '']">{{ row.status === 1 ? '启用' : '停用' }}</span></template></el-table-column>
        <el-table-column label="操作" width="170" fixed="right"><template #default="{ row }"><el-button link type="primary" :icon="Pencil" @click="openLeague(row)">编辑</el-button><el-button link type="danger" :icon="Trash2" @click="remove(row.id)">删除</el-button></template></el-table-column>
      </el-table>

      <el-table v-else-if="activeTab === 'teams'" :data="teamPage.items" v-loading="loading">
        <el-table-column label="球队" min-width="180"><template #default="{ row }"><strong>{{ row.name }}</strong><small class="muted inline-note">{{ row.shortName || '-' }}</small></template></el-table-column>
        <el-table-column prop="leagueName" label="联赛" min-width="140" />
        <el-table-column prop="country" label="国家" width="110" />
        <el-table-column prop="ranking" label="排名" width="80" />
        <el-table-column prop="points" label="积分" width="80" />
        <el-table-column prop="formText" label="近况" width="120" />
        <el-table-column label="操作" width="170" fixed="right"><template #default="{ row }"><el-button link type="primary" :icon="Pencil" @click="openTeam(row)">编辑</el-button><el-button link type="danger" :icon="Trash2" @click="remove(row.id)">删除</el-button></template></el-table-column>
      </el-table>

      <el-table v-else-if="activeTab === 'players'" :data="playerPage.items" v-loading="loading">
        <el-table-column prop="name" label="球员" min-width="150" />
        <el-table-column prop="teamName" label="球队" min-width="150" />
        <el-table-column prop="position" label="位置" width="100" />
        <el-table-column prop="shirtNumber" label="号码" width="80" />
        <el-table-column prop="nationality" label="国籍" width="120" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column label="操作" width="170" fixed="right"><template #default="{ row }"><el-button link type="primary" :icon="Pencil" @click="openPlayer(row)">编辑</el-button><el-button link type="danger" :icon="Trash2" @click="remove(row.id)">删除</el-button></template></el-table-column>
      </el-table>

      <el-table v-else-if="activeTab === 'news'" :data="newsPage.items" v-loading="loading">
        <el-table-column prop="title" label="标题" min-width="260" show-overflow-tooltip />
        <el-table-column prop="matchId" label="比赛" width="90" />
        <el-table-column prop="teamName" label="球队" min-width="130" />
        <el-table-column prop="source" label="来源" width="110" />
        <el-table-column prop="sentiment" label="情绪" width="90" />
        <el-table-column prop="impactLevel" label="影响" width="90" />
        <el-table-column prop="publishedAt" label="发布时间" min-width="160" />
        <el-table-column label="操作" width="170" fixed="right"><template #default="{ row }"><el-button link type="primary" :icon="Pencil" @click="openNews(row)">编辑</el-button><el-button link type="danger" :icon="Trash2" @click="remove(row.id)">删除</el-button></template></el-table-column>
      </el-table>

      <el-table v-else-if="activeTab === 'injuries'" :data="injuryPage.items" v-loading="loading">
        <el-table-column prop="playerName" label="球员" min-width="140" />
        <el-table-column prop="teamName" label="球队" min-width="140" />
        <el-table-column prop="matchId" label="比赛" width="90" />
        <el-table-column prop="reason" label="原因" min-width="180" show-overflow-tooltip />
        <el-table-column prop="impactLevel" label="影响" width="90" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="source" label="来源" width="100" />
        <el-table-column label="操作" width="170" fixed="right"><template #default="{ row }"><el-button link type="primary" :icon="Pencil" @click="openInjury(row)">编辑</el-button><el-button link type="danger" :icon="Trash2" @click="remove(row.id)">删除</el-button></template></el-table-column>
      </el-table>

      <el-table v-else-if="activeTab === 'headToHead'" :data="headPage.items" v-loading="loading">
        <el-table-column prop="matchTime" label="时间" min-width="160" />
        <el-table-column label="对阵" min-width="260"><template #default="{ row }"><strong>{{ row.homeTeam }}</strong><span class="muted inline-note">{{ row.homeScore ?? '-' }} : {{ row.awayScore ?? '-' }}</span><strong>{{ row.awayTeam }}</strong></template></el-table-column>
        <el-table-column prop="leagueName" label="赛事" min-width="130" />
        <el-table-column prop="result" label="结果" width="100" />
        <el-table-column label="操作" width="170" fixed="right"><template #default="{ row }"><el-button link type="primary" :icon="Pencil" @click="openHead(row)">编辑</el-button><el-button link type="danger" :icon="Trash2" @click="remove(row.id)">删除</el-button></template></el-table-column>
      </el-table>

      <el-table v-else :data="formPage.items" v-loading="loading">
        <el-table-column prop="teamName" label="球队" min-width="140" />
        <el-table-column prop="matchTime" label="时间" min-width="160" />
        <el-table-column prop="opponentName" label="对手" min-width="140" />
        <el-table-column prop="homeAway" label="主客" width="90" />
        <el-table-column label="比分" width="100"><template #default="{ row }">{{ row.goalsFor ?? '-' }} : {{ row.goalsAgainst ?? '-' }}</template></el-table-column>
        <el-table-column prop="result" label="结果" width="90" />
        <el-table-column label="操作" width="170" fixed="right"><template #default="{ row }"><el-button link type="primary" :icon="Pencil" @click="openForm(row)">编辑</el-button><el-button link type="danger" :icon="Trash2" @click="remove(row.id)">删除</el-button></template></el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination v-model:current-page="currentPageState.page" v-model:page-size="currentPageState.pageSize" layout="total, sizes, prev, pager, next" :total="currentTotal" @change="loadActive" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="820px" append-to-body align-center>
      <el-form label-position="top">
        <div v-if="activeTab === 'leagues'" class="dialog-grid">
          <el-form-item label="赛事名称"><el-input v-model="leagueForm.name" /></el-form-item>
          <el-form-item label="国家"><el-input v-model="leagueForm.country" /></el-form-item>
          <el-form-item label="级别"><el-input v-model="leagueForm.levelName" /></el-form-item>
          <el-form-item label="赛季"><el-input v-model="leagueForm.season" /></el-form-item>
          <el-form-item class="full" label="Logo URL"><el-input v-model="leagueForm.logoUrl" /></el-form-item>
          <el-form-item label="启用"><el-switch v-model="leagueForm.enabled" /></el-form-item>
        </div>

        <div v-else-if="activeTab === 'teams'" class="dialog-grid">
          <el-form-item label="球队名称"><el-input v-model="teamForm.name" /></el-form-item>
          <el-form-item label="简称"><el-input v-model="teamForm.shortName" /></el-form-item>
          <el-form-item label="联赛"><el-select v-model="teamForm.leagueId" clearable filterable><el-option v-for="league in leagues" :key="league.id" :label="leagueLabel(league)" :value="league.id" /></el-select></el-form-item>
          <el-form-item label="国家"><el-input v-model="teamForm.country" /></el-form-item>
          <el-form-item label="城市"><el-input v-model="teamForm.city" /></el-form-item>
          <el-form-item label="Logo URL"><el-input v-model="teamForm.logoUrl" /></el-form-item>
          <el-form-item label="排名"><el-input-number v-model="teamForm.ranking" :min="1" /></el-form-item>
          <el-form-item label="积分"><el-input-number v-model="teamForm.points" :min="0" /></el-form-item>
          <el-form-item label="近况"><el-input v-model="teamForm.formText" placeholder="W-D-L-W-W" /></el-form-item>
          <el-form-item label="启用"><el-switch v-model="teamForm.enabled" /></el-form-item>
        </div>

        <div v-else-if="activeTab === 'players'" class="dialog-grid">
          <el-form-item label="球队"><el-select v-model="playerForm.teamId" filterable><el-option v-for="team in teams" :key="team.id" :label="teamLabel(team)" :value="team.id" /></el-select></el-form-item>
          <el-form-item label="球员名称"><el-input v-model="playerForm.name" /></el-form-item>
          <el-form-item label="位置"><el-input v-model="playerForm.position" /></el-form-item>
          <el-form-item label="号码"><el-input-number v-model="playerForm.shirtNumber" :min="0" /></el-form-item>
          <el-form-item label="国籍"><el-input v-model="playerForm.nationality" /></el-form-item>
          <el-form-item label="状态"><el-select v-model="playerForm.status"><el-option label="可出战" value="active" /><el-option label="伤停" value="injured" /><el-option label="停赛" value="suspended" /></el-select></el-form-item>
        </div>

        <div v-else-if="activeTab === 'news'" class="dialog-grid">
          <el-form-item label="比赛 ID"><el-input-number v-model="newsForm.matchId" :min="1" /></el-form-item>
          <el-form-item label="关联球队"><el-select v-model="newsForm.teamId" clearable filterable><el-option v-for="team in teams" :key="team.id" :label="teamLabel(team)" :value="team.id" /></el-select></el-form-item>
          <el-form-item class="full" label="标题"><el-input v-model="newsForm.title" /></el-form-item>
          <el-form-item label="来源"><el-input v-model="newsForm.source" /></el-form-item>
          <el-form-item label="发布时间"><el-date-picker v-model="newsForm.publishedAt" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" /></el-form-item>
          <el-form-item label="情绪"><el-select v-model="newsForm.sentiment" clearable><el-option label="正面" value="positive" /><el-option label="中性" value="neutral" /><el-option label="负面" value="negative" /></el-select></el-form-item>
          <el-form-item label="影响级别"><el-select v-model="newsForm.impactLevel" clearable><el-option label="高" value="high" /><el-option label="中" value="medium" /><el-option label="低" value="low" /></el-select></el-form-item>
          <el-form-item class="full" label="URL"><el-input v-model="newsForm.url" /></el-form-item>
          <el-form-item class="full" label="关键词"><el-input v-model="newsForm.keywords" placeholder="逗号分隔" /></el-form-item>
          <el-form-item class="full" label="摘要"><el-input v-model="newsForm.summary" type="textarea" :rows="4" /></el-form-item>
        </div>

        <div v-else-if="activeTab === 'injuries'" class="dialog-grid">
          <el-form-item label="比赛 ID"><el-input-number v-model="injuryForm.matchId" :min="1" /></el-form-item>
          <el-form-item label="球队"><el-select v-model="injuryForm.teamId" clearable filterable><el-option v-for="team in teams" :key="team.id" :label="teamLabel(team)" :value="team.id" /></el-select></el-form-item>
          <el-form-item label="球员名称"><el-input v-model="injuryForm.playerName" /></el-form-item>
          <el-form-item label="球员 ID"><el-input-number v-model="injuryForm.playerId" :min="1" /></el-form-item>
          <el-form-item class="full" label="原因"><el-input v-model="injuryForm.reason" /></el-form-item>
          <el-form-item label="影响级别"><el-select v-model="injuryForm.impactLevel"><el-option label="高" value="high" /><el-option label="中" value="medium" /><el-option label="低" value="low" /></el-select></el-form-item>
          <el-form-item label="状态"><el-select v-model="injuryForm.status"><el-option label="缺阵" value="out" /><el-option label="出战成疑" value="doubtful" /><el-option label="停赛" value="suspended" /></el-select></el-form-item>
          <el-form-item label="预计回归"><el-date-picker v-model="injuryForm.expectedReturnAt" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" /></el-form-item>
          <el-form-item label="来源"><el-input v-model="injuryForm.source" /></el-form-item>
        </div>

        <div v-else-if="activeTab === 'headToHead'" class="dialog-grid">
          <el-form-item label="主队"><el-input v-model="headForm.homeTeam" /></el-form-item>
          <el-form-item label="客队"><el-input v-model="headForm.awayTeam" /></el-form-item>
          <el-form-item label="主队 ID"><el-input-number v-model="headForm.homeTeamId" :min="1" /></el-form-item>
          <el-form-item label="客队 ID"><el-input-number v-model="headForm.awayTeamId" :min="1" /></el-form-item>
          <el-form-item label="赛事"><el-input v-model="headForm.leagueName" /></el-form-item>
          <el-form-item label="时间"><el-date-picker v-model="headForm.matchTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" /></el-form-item>
          <el-form-item label="主队比分"><el-input-number v-model="headForm.homeScore" :min="0" /></el-form-item>
          <el-form-item label="客队比分"><el-input-number v-model="headForm.awayScore" :min="0" /></el-form-item>
          <el-form-item label="结果"><el-select v-model="headForm.result"><el-option label="主胜" value="home_win" /><el-option label="平局" value="draw" /><el-option label="客胜" value="away_win" /></el-select></el-form-item>
        </div>

        <div v-else class="dialog-grid">
          <el-form-item label="球队"><el-select v-model="formForm.teamId" clearable filterable @change="syncFormTeamName"><el-option v-for="team in teams" :key="team.id" :label="teamLabel(team)" :value="team.id" /></el-select></el-form-item>
          <el-form-item label="球队名称"><el-input v-model="formForm.teamName" /></el-form-item>
          <el-form-item label="赛事"><el-input v-model="formForm.leagueName" /></el-form-item>
          <el-form-item label="时间"><el-date-picker v-model="formForm.matchTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" /></el-form-item>
          <el-form-item label="对手"><el-input v-model="formForm.opponentName" /></el-form-item>
          <el-form-item label="主客"><el-select v-model="formForm.homeAway"><el-option label="主场" value="home" /><el-option label="客场" value="away" /></el-select></el-form-item>
          <el-form-item label="进球"><el-input-number v-model="formForm.goalsFor" :min="0" /></el-form-item>
          <el-form-item label="失球"><el-input-number v-model="formForm.goalsAgainst" :min="0" /></el-form-item>
          <el-form-item label="结果"><el-select v-model="formForm.result"><el-option label="胜" value="W" /><el-option label="平" value="D" /><el-option label="负" value="L" /></el-select></el-form-item>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Pencil, Plus, Search, Trash2 } from 'lucide-vue-next'
import { api, type PageResult } from '../../utils/api'
import type { HeadToHeadRecord, Injury, League, MatchNews, Player, RecentForm, Team } from '../../types'

type TabName = 'leagues' | 'teams' | 'players' | 'news' | 'injuries' | 'headToHead' | 'recentForms'

const activeTab = ref<TabName>('leagues')
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const query = reactive({ keyword: '', leagueId: undefined as number | undefined, teamId: undefined as number | undefined, matchId: undefined as number | undefined })
const leagues = ref<League[]>([])
const teams = ref<Team[]>([])

const leaguePage = reactive<PageResult<League>>({ items: [], page: 1, pageSize: 20, total: 0 })
const teamPage = reactive<PageResult<Team>>({ items: [], page: 1, pageSize: 20, total: 0 })
const playerPage = reactive<PageResult<Player>>({ items: [], page: 1, pageSize: 20, total: 0 })
const newsPage = reactive<PageResult<MatchNews>>({ items: [], page: 1, pageSize: 20, total: 0 })
const injuryPage = reactive<PageResult<Injury>>({ items: [], page: 1, pageSize: 20, total: 0 })
const headPage = reactive<PageResult<HeadToHeadRecord>>({ items: [], page: 1, pageSize: 20, total: 0 })
const formPage = reactive<PageResult<RecentForm>>({ items: [], page: 1, pageSize: 20, total: 0 })

const leagueForm = reactive({ name: '', country: '', levelName: '', season: '', logoUrl: '', enabled: true })
const teamForm = reactive({ leagueId: undefined as number | undefined, name: '', shortName: '', country: '', city: '', logoUrl: '', ranking: undefined as number | undefined, points: undefined as number | undefined, formText: '', enabled: true })
const playerForm = reactive({ teamId: undefined as number | undefined, name: '', position: '', shirtNumber: undefined as number | undefined, nationality: '', status: 'active' })
const newsForm = reactive({ matchId: undefined as number | undefined, teamId: undefined as number | undefined, title: '', url: '', source: '', summary: '', sentiment: 'neutral', impactLevel: 'medium', keywords: '', publishedAt: '' })
const injuryForm = reactive({ matchId: undefined as number | undefined, teamId: undefined as number | undefined, playerId: undefined as number | undefined, playerName: '', reason: '', impactLevel: 'medium', expectedReturnAt: '', status: 'out', source: '' })
const headForm = reactive({ homeTeamId: undefined as number | undefined, awayTeamId: undefined as number | undefined, homeTeam: '', awayTeam: '', leagueName: '', matchTime: '', homeScore: undefined as number | undefined, awayScore: undefined as number | undefined, result: 'home_win' })
const formForm = reactive({ teamId: undefined as number | undefined, teamName: '', leagueName: '', matchTime: '', opponentName: '', homeAway: 'home', goalsFor: undefined as number | undefined, goalsAgainst: undefined as number | undefined, result: 'W' })

const pageMap = { leagues: leaguePage, teams: teamPage, players: playerPage, news: newsPage, injuries: injuryPage, headToHead: headPage, recentForms: formPage }
const activeTitle = computed(() => ({ leagues: '联赛', teams: '球队', players: '球员', news: '新闻', injuries: '伤停', headToHead: '交锋', recentForms: '战绩' })[activeTab.value])
const dialogTitle = computed(() => `${editingId.value ? '编辑' : '新增'}${activeTitle.value}`)
const currentPageState = computed(() => pageMap[activeTab.value])
const currentTotal = computed(() => pageMap[activeTab.value].total)
const usesTeamFilter = computed(() => ['players', 'news', 'injuries', 'headToHead', 'recentForms'].includes(activeTab.value))
const usesMatchFilter = computed(() => ['news', 'injuries'].includes(activeTab.value))

onMounted(async () => {
  await loadOptions()
  await loadActive()
})

async function loadOptions() {
  leagues.value = await api.get<League[]>('/admin/match-data/leagues/options')
  teams.value = await api.get<Team[]>('/admin/match-data/teams/options')
}

async function loadActive() {
  loading.value = true
  try {
    const page = pageMap[activeTab.value]
    const common = { page: page.page, pageSize: page.pageSize, keyword: query.keyword || undefined }
    if (activeTab.value === 'leagues') Object.assign(leaguePage, await api.get<PageResult<League>>('/admin/match-data/leagues', { params: common }))
    else if (activeTab.value === 'teams') Object.assign(teamPage, await api.get<PageResult<Team>>('/admin/match-data/teams', { params: { ...common, leagueId: query.leagueId } }))
    else if (activeTab.value === 'players') Object.assign(playerPage, await api.get<PageResult<Player>>('/admin/match-data/players', { params: { ...common, teamId: query.teamId } }))
    else if (activeTab.value === 'news') Object.assign(newsPage, await api.get<PageResult<MatchNews>>('/admin/match-data/news', { params: { ...common, teamId: query.teamId, matchId: query.matchId } }))
    else if (activeTab.value === 'injuries') Object.assign(injuryPage, await api.get<PageResult<Injury>>('/admin/match-data/injuries', { params: { ...common, teamId: query.teamId, matchId: query.matchId } }))
    else if (activeTab.value === 'headToHead') Object.assign(headPage, await api.get<PageResult<HeadToHeadRecord>>('/admin/match-data/head-to-head', { params: { ...common, teamId: query.teamId } }))
    else Object.assign(formPage, await api.get<PageResult<RecentForm>>('/admin/match-data/recent-forms', { params: { ...common, teamId: query.teamId } }))
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  resetForms()
  dialogVisible.value = true
}

function resetForms() {
  Object.assign(leagueForm, { name: '', country: '', levelName: '', season: '', logoUrl: '', enabled: true })
  Object.assign(teamForm, { leagueId: undefined, name: '', shortName: '', country: '', city: '', logoUrl: '', ranking: undefined, points: undefined, formText: '', enabled: true })
  Object.assign(playerForm, { teamId: undefined, name: '', position: '', shirtNumber: undefined, nationality: '', status: 'active' })
  Object.assign(newsForm, { matchId: undefined, teamId: undefined, title: '', url: '', source: '', summary: '', sentiment: 'neutral', impactLevel: 'medium', keywords: '', publishedAt: '' })
  Object.assign(injuryForm, { matchId: undefined, teamId: undefined, playerId: undefined, playerName: '', reason: '', impactLevel: 'medium', expectedReturnAt: '', status: 'out', source: '' })
  Object.assign(headForm, { homeTeamId: undefined, awayTeamId: undefined, homeTeam: '', awayTeam: '', leagueName: '', matchTime: '', homeScore: undefined, awayScore: undefined, result: 'home_win' })
  Object.assign(formForm, { teamId: undefined, teamName: '', leagueName: '', matchTime: '', opponentName: '', homeAway: 'home', goalsFor: undefined, goalsAgainst: undefined, result: 'W' })
}

function openLeague(row: League) {
  editingId.value = row.id
  Object.assign(leagueForm, { name: row.name, country: row.country || '', levelName: row.levelName || '', season: row.season || '', logoUrl: row.logoUrl || '', enabled: row.status === 1 })
  dialogVisible.value = true
}

function openTeam(row: Team) {
  editingId.value = row.id
  Object.assign(teamForm, { leagueId: row.leagueId, name: row.name, shortName: row.shortName || '', country: row.country || '', city: row.city || '', logoUrl: row.logoUrl || '', ranking: row.ranking, points: row.points, formText: row.formText || '', enabled: row.status === 1 })
  dialogVisible.value = true
}

function openPlayer(row: Player) {
  editingId.value = row.id
  Object.assign(playerForm, { teamId: row.teamId, name: row.name, position: row.position || '', shirtNumber: row.shirtNumber, nationality: row.nationality || '', status: row.status })
  dialogVisible.value = true
}

function openNews(row: MatchNews) {
  editingId.value = row.id
  Object.assign(newsForm, { matchId: row.matchId, teamId: row.teamId, title: row.title, url: row.url || '', source: row.source || '', summary: row.summary || '', sentiment: row.sentiment || 'neutral', impactLevel: row.impactLevel || 'medium', keywords: row.keywords || '', publishedAt: row.publishedAt || '' })
  dialogVisible.value = true
}

function openInjury(row: Injury) {
  editingId.value = row.id
  Object.assign(injuryForm, { matchId: row.matchId, teamId: row.teamId, playerId: row.playerId, playerName: row.playerName, reason: row.reason || '', impactLevel: row.impactLevel || 'medium', expectedReturnAt: row.expectedReturnAt || '', status: row.status, source: row.source || '' })
  dialogVisible.value = true
}

function openHead(row: HeadToHeadRecord) {
  editingId.value = row.id
  Object.assign(headForm, { homeTeamId: row.homeTeamId, awayTeamId: row.awayTeamId, homeTeam: row.homeTeam, awayTeam: row.awayTeam, leagueName: row.leagueName || '', matchTime: row.matchTime, homeScore: row.homeScore, awayScore: row.awayScore, result: row.result || 'home_win' })
  dialogVisible.value = true
}

function openForm(row: RecentForm) {
  editingId.value = row.id
  Object.assign(formForm, { teamId: row.teamId, teamName: row.teamName, leagueName: row.leagueName || '', matchTime: row.matchTime, opponentName: row.opponentName, homeAway: row.homeAway || 'home', goalsFor: row.goalsFor, goalsAgainst: row.goalsAgainst, result: row.result || 'W' })
  dialogVisible.value = true
}

async function save() {
  saving.value = true
  try {
    const endpoints: Record<TabName, string> = {
      leagues: '/admin/match-data/leagues',
      teams: '/admin/match-data/teams',
      players: '/admin/match-data/players',
      news: '/admin/match-data/news',
      injuries: '/admin/match-data/injuries',
      headToHead: '/admin/match-data/head-to-head',
      recentForms: '/admin/match-data/recent-forms'
    }
    const payload = currentPayload()
    const url = endpoints[activeTab.value]
    if (editingId.value) await api.put(`${url}/${editingId.value}`, payload)
    else await api.post(url, payload)
    ElMessage.success('资料已保存')
    dialogVisible.value = false
    await loadOptions()
    await loadActive()
  } finally {
    saving.value = false
  }
}

async function remove(id: number) {
  await ElMessageBox.confirm(`确认删除这条${activeTitle.value}资料？`, '删除确认')
  await api.delete(`${endpointOf(activeTab.value)}/${id}`)
  ElMessage.success('资料已删除')
  await loadOptions()
  await loadActive()
}

function currentPayload() {
  if (activeTab.value === 'leagues') return { ...leagueForm, status: leagueForm.enabled ? 1 : 0 }
  if (activeTab.value === 'teams') return { ...teamForm, status: teamForm.enabled ? 1 : 0 }
  if (activeTab.value === 'players') return { ...playerForm }
  if (activeTab.value === 'news') return emptyToNull({ ...newsForm })
  if (activeTab.value === 'injuries') return emptyToNull({ ...injuryForm })
  if (activeTab.value === 'headToHead') return { ...headForm }
  return { ...formForm }
}

function endpointOf(tab: TabName) {
  const endpoints: Record<TabName, string> = {
    leagues: '/admin/match-data/leagues',
    teams: '/admin/match-data/teams',
    players: '/admin/match-data/players',
    news: '/admin/match-data/news',
    injuries: '/admin/match-data/injuries',
    headToHead: '/admin/match-data/head-to-head',
    recentForms: '/admin/match-data/recent-forms'
  }
  return endpoints[tab]
}

function emptyToNull<T extends Record<string, unknown>>(value: T) {
  return Object.fromEntries(Object.entries(value).map(([key, item]) => [key, item === '' ? null : item]))
}

function syncFormTeamName() {
  const team = teams.value.find((item) => item.id === formForm.teamId)
  if (team) formForm.teamName = team.name
}

function teamLabel(team: Team) {
  return `${team.name}${team.leagueName ? ` · ${team.leagueName}` : ''}`
}

function leagueLabel(league: League) {
  return `${league.name}${league.season ? ` · ${league.season}` : ''}`
}
</script>

<style scoped>
.match-data-page :deep(.el-tabs__header) {
  margin-bottom: 14px;
}

.data-toolbar {
  margin-bottom: 14px;
  box-shadow: none;
}

.inline-note {
  margin-left: 8px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  padding-top: 14px;
}
</style>
