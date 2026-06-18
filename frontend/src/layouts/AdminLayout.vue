<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <RouterLink class="brand" to="/admin">
        <div class="brand-mark">
          <ShieldCheck :size="22" />
        </div>
        <span>
          <strong>Football AI</strong>
          <small>Match Intelligence</small>
        </span>
      </RouterLink>

      <div class="side-card">
        <span>Today Focus</span>
        <strong>赔率异常与赛前情报</strong>
        <small>按比赛维度沉淀 AI 分析结论</small>
      </div>

      <nav class="nav">
        <RouterLink v-for="item in navItems" :key="item.path" :to="item.path" class="nav-item">
          <component :is="item.icon" :size="18" />
          <span>{{ item.label }}</span>
        </RouterLink>
      </nav>
    </aside>

    <main class="admin-main">
      <header class="topbar">
        <div class="top-title">
          <p>{{ routeTitle }}</p>
          <strong>{{ routeCaption }}</strong>
        </div>
        <div class="top-actions">
          <div class="live-chip">
            <Activity :size="15" />
            <span>Control Room</span>
          </div>
          <el-button :icon="ExternalLink" @click="router.push('/')">用户端</el-button>
          <el-dropdown>
            <el-button class="user-button">
              {{ auth.profile?.nickname || auth.profile?.username || '管理员' }}
              <ChevronDown :size="16" />
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <section class="admin-content">
        <RouterView />
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Activity,
  BarChart3,
  Bot,
  BrainCircuit,
  ChevronDown,
  DatabaseZap,
  Database,
  ExternalLink,
  FileText,
  History,
  LayoutTemplate,
  Layers3,
  Play,
  Search,
  ShieldCheck,
  Target,
  Trophy,
  UserCog
} from 'lucide-vue-next'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const navItems = [
  { path: '/admin/overview', label: '运营总览', icon: BarChart3, caption: 'MVP 闭环、数据状态、快捷入口' },
  { path: '/admin/matches', label: '比赛与赔率', icon: Trophy, caption: '赛程、盘口、手工数据录入' },
  { path: '/admin/reports', label: '分析报告', icon: FileText, caption: '生成、审核、发布 AI 报告' },
  { path: '/admin/agents', label: '智能体', icon: Bot, caption: '多专家工作流与提示词' },
  { path: '/admin/match-data', label: '赛事资料', icon: Layers3, caption: '联赛、球队、新闻、伤停和历史数据' },
  { path: '/admin/ai-providers', label: 'AI 服务商', icon: DatabaseZap, caption: '模型路由和调用参数' },
  { path: '/admin/search-providers', label: '搜索服务商', icon: Search, caption: '新闻、网页、情报源配置' },
  { path: '/admin/data-sources', label: '数据源', icon: Database, caption: '赛程、赔率、新闻、伤停等采集入口' },
  { path: '/admin/crawler-jobs', label: '采集任务', icon: Play, caption: '阶段 D 自动化采集与任务调度' },
  { path: '/admin/analysis-templates', label: '分析模板', icon: LayoutTemplate, caption: '报告结构、Prompt 片段和合规规则' },
  { path: '/admin/hit-rate', label: '命中率看板', icon: Target, caption: '阶段 F：胜平负、比分、任一命中、Wilson 区间、偏差分析' },
  { path: '/admin/operation-logs', label: '操作日志', icon: History, caption: '关键配置、审核和登录审计记录' },
  { path: '/admin/ai-call-logs', label: 'AI 调用日志', icon: BrainCircuit, caption: '模型调用、Token、耗时和失败原因' },
  { path: '/admin/rbac', label: '权限管理', icon: UserCog, caption: '管理员、角色和权限分配' }
]

const current = computed(() => navItems.find((item) => route.path.startsWith(item.path)))
const routeTitle = computed(() => current.value?.label || '后台')
const routeCaption = computed(() => current.value?.caption || '赛事分析运营工作台')

function logout() {
  auth.logout()
  router.push('/admin/login')
}
</script>

<style scoped>
.admin-shell {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 276px minmax(0, 1fr);
  background:
    linear-gradient(90deg, rgba(17, 91, 58, 0.045) 1px, transparent 1px),
    linear-gradient(0deg, rgba(17, 91, 58, 0.045) 1px, transparent 1px),
    #eef1e8;
  background-size: 34px 34px;
}

.admin-sidebar {
  position: sticky;
  top: 0;
  height: 100vh;
  padding: 18px;
  background:
    linear-gradient(180deg, rgba(191, 215, 93, 0.12), transparent 38%),
    #0d1712;
  color: #edf4ec;
  border-right: 1px solid rgba(255, 255, 255, 0.08);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 6px 18px;
}

.brand-mark {
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  background: #cfe86a;
  color: #102017;
  box-shadow: 0 12px 30px rgba(207, 232, 106, 0.18);
}

.brand strong,
.brand small {
  display: block;
}

.brand strong {
  font-size: 18px;
}

.brand small {
  margin-top: 2px;
  color: #9fb0a5;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.side-card {
  margin: 12px 0 18px;
  padding: 14px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 8px;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.09), rgba(255, 255, 255, 0.02)),
    rgba(255, 255, 255, 0.04);
}

.side-card span,
.side-card small {
  display: block;
  color: #a9b8af;
  font-size: 12px;
}

.side-card strong {
  display: block;
  margin: 8px 0 8px;
  line-height: 1.35;
}

.nav {
  display: grid;
  gap: 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  min-height: 44px;
  padding: 11px 12px;
  color: #cbd7ce;
  border-radius: 8px;
  transition: background 180ms ease, color 180ms ease, transform 180ms ease;
}

.nav-item.router-link-active,
.nav-item:hover {
  background: #dbeee2;
  color: #0f3724;
  transform: translateX(2px);
}

.admin-main {
  min-width: 0;
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 5;
  min-height: 78px;
  padding: 14px 30px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  background: rgba(249, 250, 244, 0.82);
  border-bottom: 1px solid rgba(216, 222, 211, 0.9);
  backdrop-filter: blur(18px);
}

.top-title p {
  margin: 0 0 4px;
  color: var(--pitch);
  font-size: 20px;
  font-weight: 900;
}

.top-title strong {
  color: var(--muted);
  font-size: 13px;
  font-weight: 680;
}

.top-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.live-chip {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  height: 32px;
  padding: 0 11px;
  border: 1px solid var(--line);
  border-radius: 999px;
  background: #fff;
  color: var(--pitch);
  font-size: 12px;
  font-weight: 850;
}

.user-button {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.admin-content {
  padding: 26px 30px 46px;
}

@media (max-width: 960px) {
  .admin-shell {
    grid-template-columns: 1fr;
  }

  .admin-sidebar {
    position: relative;
    height: auto;
  }

  .side-card {
    display: none;
  }

  .nav {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .topbar {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
