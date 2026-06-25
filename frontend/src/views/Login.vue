<template>
  <div class="login-page">
    <div class="login-bg-decor">
      <span class="decor-circle decor-1"></span>
      <span class="decor-circle decor-2"></span>
      <span class="decor-circle decor-3"></span>
      <span class="decor-float decor-f1">📚</span>
      <span class="decor-float decor-f2">📖</span>
      <span class="decor-float decor-f3">✨</span>
    </div>
    <div class="login-card">
      <div class="card-header">
        <div class="card-logo">
          <span class="logo-emoji">📚</span>
        </div>
        <h2 class="card-title">欢迎回来</h2>
        <p class="card-sub">登录 BookSwap 继续淘书之旅</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0" size="large">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" class="custom-input" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password class="custom-input" />
        </el-form-item>
        <el-form-item>
          <button class="login-btn" :class="{ loading: loading }" @click.prevent="handleLogin" :disabled="loading">
            <span v-if="!loading">登 录</span>
            <span v-else class="btn-loading">登录中...</span>
          </button>
        </el-form-item>
      </el-form>
      <div class="card-footer">
        还没有账号？<router-link to="/register" class="link">立即注册 →</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const store = useStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    await store.dispatch('login', { username: form.username, password: form.password })
    ElMessage.success('登录成功 🎉')
    router.push('/home')
  } catch (error) {
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 200px);
  position: relative;
  overflow: hidden;
}

.login-bg-decor {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.decor-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.12;
}
.decor-1 {
  width: 300px; height: 300px;
  background: var(--pink);
  top: -80px; left: -80px;
  animation: float 6s ease-in-out infinite;
}
.decor-2 {
  width: 200px; height: 200px;
  background: var(--purple);
  bottom: -60px; right: -40px;
  animation: float 5s ease-in-out 1s infinite;
}
.decor-3 {
  width: 150px; height: 150px;
  background: var(--cyan);
  top: 50%; right: 10%;
  animation: float 7s ease-in-out 2s infinite;
}

.decor-float {
  position: absolute;
  font-size: 32px;
  animation: float 4s ease-in-out infinite;
}
.decor-f1 { top: 15%; left: 10%; animation-delay: 0s; }
.decor-f2 { bottom: 20%; right: 15%; animation-delay: 1.5s; }
.decor-f3 { top: 40%; right: 8%; animation-delay: 0.8s; }

.login-card {
  width: 420px;
  padding: 48px 40px;
  background: rgba(255,255,255,0.9);
  backdrop-filter: blur(20px);
  border-radius: var(--radius-xl);
  border: 2px solid var(--border-color);
  box-shadow: var(--shadow-lg);
  position: relative;
  z-index: 1;
  animation: bounce-in 0.5s ease;
}

.card-header {
  text-align: center;
  margin-bottom: 36px;
}

.card-logo {
  width: 64px; height: 64px;
  background: var(--gradient-pink-purple);
  border-radius: 18px;
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 16px;
  box-shadow: 0 8px 24px rgba(255, 107, 157, 0.3);
  animation: float 3s ease-in-out infinite;
}

.logo-emoji { font-size: 30px; }

.card-title {
  font-size: 26px; font-weight: 800;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 8px;
}

.card-sub { font-size: 14px; color: var(--text-muted); }

.custom-input :deep(.el-input__wrapper) {
  border-radius: 14px !important;
  padding: 4px 16px !important;
  background: var(--bg-secondary) !important;
}

.login-btn {
  width: 100%;
  padding: 14px;
  background: var(--gradient-pink-purple);
  color: #fff;
  border: none;
  border-radius: 14px;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: var(--shadow-pink);
  letter-spacing: 4px;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 28px rgba(255, 107, 157, 0.4);
}

.login-btn.loading {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn-loading {
  animation: shimmer 1.5s linear infinite;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.3), transparent);
  background-size: 200% 100%;
}

.card-footer {
  text-align: center;
  font-size: 14px;
  color: var(--text-muted);
  margin-top: 24px;
}

.link {
  color: var(--purple);
  font-weight: 700;
  cursor: pointer;
  transition: color 0.3s;
}
.link:hover { color: var(--pink); }
</style>
