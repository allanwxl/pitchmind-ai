<template>
  <main class="public-shell">
    <header class="public-top">
      <RouterLink class="public-brand" to="/">
        <ArrowLeft :size="20" />
        <strong>返回首页</strong>
      </RouterLink>
      <RouterLink class="admin-link" to="/admin">管理后台</RouterLink>
    </header>

    <section v-if="!userStore.isAuthenticated" class="empty-card">
      <h2>请先登录</h2>
      <p>登录后可以查看个人资料、收藏比赛、访问完整 AI 分析报告。</p>
      <RouterLink class="primary" to="/auth">前往登录</RouterLink>
    </section>

    <template v-else>
      <section class="profile-card">
        <div class="profile-top">
          <div class="avatar">{{ avatarLetter }}</div>
          <div>
            <h1>{{ userStore.profile?.nickname || userStore.profile?.username || '用户' }}</h1>
            <p>
              <span>{{ levelLabel }}</span>
              <el-tag v-if="userStore.isMember" effect="plain" type="success" size="small">{{ levelLabel }}</el-tag>
              <el-tag v-else effect="plain" size="small">免费</el-tag>
            </p>
            <small>{{ userStore.profile?.email || userStore.profile?.phone || '尚未绑定邮箱/手机号' }}</small>
          </div>
          <el-button type="danger" plain :icon="LogOut" @click="logout">退出登录</el-button>
        </div>

        <div class="benefit-grid">
          <div :class="['benefit', { active: userStore.isMember }]">
            <h3>免费 (Free)</h3>
            <p>查看比赛列表、赔率走势、新闻与伤停；浏览 AI 报告摘要。</p>
          </div>
          <div :class="['benefit', { active: userStore.isMember }]">
            <h3>会员 (Member)</h3>
            <p>解锁完整 AI 分析报告、关键依据列表、推荐方向解读。</p>
          </div>
          <div :class="['benefit', { active: userStore.isPremium }]">
            <h3>高级会员 (Premium)</h3>
            <p>查看历史命中率、偏差分析、按赛事/智能体的统计明细。</p>
          </div>
        </div>
      </section>

      <section class="modern-panel panel-pad">
        <div class="section-title">
          <h2>我收藏的比赛</h2>
          <span class="status-pill">{{ favorites.length }} 场</span>
        </div>
        <div v-if="favorites.length" class="favorite-list">
          <RouterLink
            v-for="item in favorites"
            :key="item.id"
            class="favorite-card"
            :to="`/matches/${item.matchId}`"
          >
            <strong>比赛 #{{ item.matchId }}</strong>
            <small>收藏于 {{ formatDate(item.createdAt) }}</small>
            <el-button size="small" type="danger" plain @click.prevent="confirmRemove(item)">取消</el-button>
          </RouterLink>
        </div>
        <el-empty v-else description="暂无收藏，去首页收藏感兴趣的比赛" />
      </section>
    </template>
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, LogOut } from 'lucide-vue-next'
import { api } from '../../utils/api'
import { useUserStore } from '../../stores/user'
import type { AppUser, FavoriteMatch } from '../../types'

const router = useRouter()
const userStore = useUserStore()
const favorites = ref<FavoriteMatch[]>([])

const avatarLetter = computed(() => {
  const name = userStore.profile?.nickname || userStore.profile?.username || 'U'
  return name.slice(0, 1).toUpperCase()
})

const levelLabel = computed(() => {
  const level = userStore.membershipLevel
  if (level === 'premium') return '高级会员'
  if (level === 'member') return '会员'
  return '免费'
})

onMounted(async () => {
  if (userStore.isAuthenticated) {
    try {
      const profile = await api.get<AppUser>('/api/auth/me')
      userStore.refreshProfile(profile)
      await loadFavorites()
    } catch {
      favorites.value = []
    }
  }
})

async function loadFavorites() {
  try {
    favorites.value = await api.get<FavoriteMatch[]>('/api/favorites')
  } catch {
    favorites.value = []
  }
}

function confirmRemove(item: FavoriteMatch) {
  ElMessageBox.confirm('确认取消收藏？', '提示', { type: 'warning' })
    .then(async () => {
      await api.delete('/api/favorites', { data: { matchId: item.matchId } })
      ElMessage.success('已取消收藏')
      loadFavorites()
    })
    .catch(() => undefined)
}

function formatDate(value?: string) {
  if (!value) return '-'
  return value.replace('T', ' ').slice(0, 16)
}

function logout() {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/auth')
}
</script>

<style scoped>
.public-shell {
  min-height: 100vh;
  padding: 22px clamp(16px, 4vw, 54px) 54px;
  background: var(--bg-base, #eef1e8);
}

.empty-card {
  max-width: 480px;
  margin: 80px auto;
  padding: 28px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: #fff;
  text-align: center;
}

.empty-card .primary {
  display: inline-block;
  margin-top: 16px;
  padding: 10px 18px;
  background: var(--pitch-deep);
  color: #fff;
  border-radius: 8px;
  font-weight: 800;
}

.profile-card {
  margin: 24px 0;
  padding: 22px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.95);
}

.profile-top {
  display: flex;
  align-items: center;
  gap: 18px;
}

.avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: var(--pitch-deep);
  color: #fff;
  display: grid;
  place-items: center;
  font-size: 24px;
  font-weight: 800;
}

.profile-top h1 {
  margin: 0;
  font-size: 24px;
}

.profile-top p {
  margin: 6px 0;
  display: flex;
  gap: 8px;
  align-items: center;
}

.profile-top small {
  color: var(--muted);
}

.benefit-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 12px;
  margin-top: 18px;
}

.benefit {
  padding: 14px 16px;
  border: 1px dashed var(--line);
  border-radius: 10px;
  background: var(--panel-soft);
}

.benefit.active {
  border-style: solid;
  border-color: rgba(17, 91, 58, 0.42);
  background: rgba(17, 91, 58, 0.08);
}

.benefit h3 {
  margin: 0 0 4px;
  font-size: 14px;
}

.benefit p {
  margin: 0;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.6;
}

.favorite-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 12px;
}

.favorite-card {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 14px 16px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: #fff;
}

.panel-pad {
  margin-bottom: 24px;
}

.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.section-title h2 {
  margin: 0;
  font-size: 18px;
}
</style>