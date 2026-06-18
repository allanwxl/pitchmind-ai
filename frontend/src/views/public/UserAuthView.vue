<template>
  <main class="public-shell auth-shell">
    <header class="public-top">
      <RouterLink class="public-brand" to="/">
        <ArrowLeft :size="20" />
        <strong>返回首页</strong>
      </RouterLink>
      <RouterLink class="admin-link" to="/admin">管理后台</RouterLink>
    </header>

    <section class="auth-card">
      <div class="auth-tabs">
        <button :class="{ active: mode === 'login' }" @click="mode = 'login'">登录</button>
        <button :class="{ active: mode === 'register' }" @click="mode = 'register'">注册</button>
      </div>

      <form v-if="mode === 'login'" class="auth-form" @submit.prevent="handleLogin">
        <label>
          <span>用户名 / 邮箱 / 手机号</span>
          <input v-model="loginForm.username" required placeholder="例如 demo@football.ai" />
        </label>
        <label>
          <span>密码</span>
          <input v-model="loginForm.password" type="password" required minlength="6" placeholder="至少 6 位" />
        </label>
        <button type="submit" class="primary" :disabled="loading">{{ loading ? '登录中…' : '登录' }}</button>
      </form>

      <form v-else class="auth-form" @submit.prevent="handleRegister">
        <label>
          <span>用户名（可选）</span>
          <input v-model="registerForm.username" placeholder="3-32 位字母数字下划线" />
        </label>
        <label>
          <span>邮箱（可选）</span>
          <input v-model="registerForm.email" type="email" placeholder="用于找回密码" />
        </label>
        <label>
          <span>手机号（可选）</span>
          <input v-model="registerForm.phone" pattern="[0-9]{6,16}" placeholder="便于手机号登录" />
        </label>
        <label>
          <span>昵称（可选）</span>
          <input v-model="registerForm.nickname" maxlength="32" />
        </label>
        <label>
          <span>密码</span>
          <input v-model="registerForm.password" type="password" required minlength="6" placeholder="至少 6 位" />
        </label>
        <p class="form-hint">用户名/邮箱/手机号至少填写一项，新注册默认 free 等级。</p>
        <button type="submit" class="primary" :disabled="loading">{{ loading ? '注册中…' : '注册并登录' }}</button>
      </form>

      <p class="footer">登录即表示同意《用户协议》和《隐私政策》。</p>
    </section>
  </main>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from 'lucide-vue-next'
import { api } from '../../utils/api'
import { useUserStore } from '../../stores/user'
import type { UserLoginResponse } from '../../types'

const router = useRouter()
const userStore = useUserStore()
const mode = ref<'login' | 'register'>('login')
const loading = ref(false)

const loginForm = reactive({ username: '', password: '' })
const registerForm = reactive({ username: '', email: '', phone: '', nickname: '', password: '' })

async function handleLogin() {
  loading.value = true
  try {
    const result = await api.post<UserLoginResponse>('/api/auth/login', loginForm)
    userStore.setSession(result.token, result.profile)
    ElMessage.success('登录成功')
    router.push('/me')
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  loading.value = true
  try {
    const result = await api.post<UserLoginResponse>('/api/auth/register', registerForm)
    userStore.setSession(result.token, result.profile)
    ElMessage.success('注册成功，已自动登录')
    router.push('/me')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-shell {
  display: grid;
  place-items: center;
  min-height: 100vh;
  padding: 24px;
}

.public-top {
  position: absolute;
  top: 20px;
  left: 20px;
  right: 20px;
  display: flex;
  justify-content: space-between;
}

.auth-card {
  width: min(420px, 100%);
  padding: 28px 32px;
  border: 1px solid var(--line);
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.95);
  box-shadow: var(--shadow);
}

.auth-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 18px;
}

.auth-tabs button {
  flex: 1;
  padding: 10px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: transparent;
  font-weight: 800;
  cursor: pointer;
}

.auth-tabs button.active {
  border-color: rgba(17, 91, 58, 0.42);
  color: var(--pitch);
  background: rgba(17, 91, 58, 0.08);
}

.auth-form {
  display: grid;
  gap: 12px;
}

.auth-form label {
  display: grid;
  gap: 6px;
  font-size: 13px;
  color: var(--muted);
}

.auth-form input {
  padding: 10px 12px;
  border: 1px solid var(--line);
  border-radius: 8px;
  font-size: 15px;
  background: #fff;
}

.auth-form input:focus {
  outline: none;
  border-color: rgba(17, 91, 58, 0.5);
  box-shadow: 0 0 0 3px rgba(17, 91, 58, 0.12);
}

.auth-form .primary {
  margin-top: 8px;
  padding: 12px;
  border: 0;
  border-radius: 10px;
  background: var(--pitch-deep);
  color: #fff;
  font-size: 15px;
  font-weight: 800;
  cursor: pointer;
}

.auth-form .primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.form-hint {
  margin: 0;
  font-size: 12px;
  color: var(--muted);
}

.footer {
  margin-top: 16px;
  text-align: center;
  color: var(--muted);
  font-size: 12px;
}
</style>