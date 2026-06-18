<template>
  <main class="login-page">
    <section class="login-panel">
      <div class="login-copy">
        <div class="brand-line">
          <div class="mark">
            <ShieldCheck :size="30" />
          </div>
          <span>Football AI Control</span>
        </div>
        <h1>赛事数据、赔率快照和多智能体报告的统一控制台。</h1>
        <div class="signal-board">
          <div>
            <span>Workflow</span>
            <strong>Data → Agent → Review</strong>
          </div>
          <div>
            <span>Mode</span>
            <strong>Manual MVP</strong>
          </div>
        </div>
        <div class="risk-note">平台仅提供概率分析、数据依据和风险提示，不构成投注建议。</div>
      </div>

      <el-form class="login-form" :model="form" @submit.prevent="submit">
        <p class="page-kicker">Secure Access</p>
        <h2>管理员登录</h2>
        <p class="form-subtitle">登录后可以维护模型服务商、智能体、比赛赔率和报告发布流程。</p>
        <el-form-item>
          <el-input v-model="form.username" size="large" placeholder="用户名" :prefix-icon="User" />
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="form.password"
            size="large"
            type="password"
            show-password
            placeholder="密码"
            :prefix-icon="KeyRound"
            @keyup.enter="submit"
          />
        </el-form-item>
        <el-button type="primary" size="large" :loading="loading" @click="submit">进入控制台</el-button>
        <p class="hint">请使用部署时初始化的管理员账号登录。</p>
      </el-form>
    </section>
  </main>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { KeyRound, ShieldCheck, User } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await auth.login(form.username, form.password)
    router.push('/admin')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 28px;
  background:
    linear-gradient(90deg, rgba(17, 91, 58, 0.08) 1px, transparent 1px),
    linear-gradient(0deg, rgba(17, 91, 58, 0.08) 1px, transparent 1px),
    radial-gradient(circle at 18% 22%, rgba(191, 215, 93, 0.32), transparent 26%),
    #eef1e8;
  background-size: 34px 34px, 34px 34px, auto, auto;
}

.login-panel {
  width: min(1080px, 100%);
  min-height: 630px;
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(360px, 0.85fr);
  border: 1px solid rgba(216, 222, 211, 0.95);
  border-radius: 8px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.86);
  box-shadow: 0 34px 100px rgba(16, 25, 20, 0.18);
  backdrop-filter: blur(18px);
}

.login-copy {
  position: relative;
  padding: 48px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  background:
    linear-gradient(135deg, rgba(207, 232, 106, 0.18), transparent 38%),
    linear-gradient(180deg, rgba(255, 255, 255, 0.08), transparent),
    #0d1712;
  color: #edf4ec;
}

.login-copy::after {
  content: "";
  position: absolute;
  inset: auto 36px 34px auto;
  width: 220px;
  height: 220px;
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 50%;
}

.brand-line {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #cfe86a;
  font-weight: 900;
}

.mark {
  width: 56px;
  height: 56px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  background: #cfe86a;
  color: #101914;
}

.login-copy h1 {
  max-width: 640px;
  margin: 0;
  font-size: clamp(38px, 5vw, 62px);
  line-height: 0.98;
  letter-spacing: 0;
}

.signal-board {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin: 28px 0 18px;
}

.signal-board div {
  padding: 14px;
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.06);
}

.signal-board span,
.signal-board strong {
  display: block;
}

.signal-board span {
  color: #a9b8af;
  font-size: 12px;
}

.signal-board strong {
  margin-top: 8px;
}

.login-form {
  padding: 48px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.login-form h2 {
  margin: 0;
  font-size: 32px;
  letter-spacing: 0;
}

.form-subtitle {
  margin: 10px 0 24px;
  color: var(--muted);
  line-height: 1.6;
}

.login-form .el-button {
  width: 100%;
}

.hint {
  margin: 14px 0 0;
  color: var(--muted);
  font-size: 13px;
}

@media (max-width: 860px) {
  .login-panel {
    grid-template-columns: 1fr;
  }

  .login-copy {
    min-height: 430px;
  }
}
</style>
