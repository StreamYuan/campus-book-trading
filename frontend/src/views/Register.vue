<template>
  <div class="register-page">
    <div class="register-bg-decor">
      <span class="decor-circle decor-1"></span>
      <span class="decor-circle decor-2"></span>
      <span class="decor-circle decor-3"></span>
      <span class="decor-float decor-f1">📝</span>
      <span class="decor-float decor-f2">🌟</span>
      <span class="decor-float decor-f3">📘</span>
    </div>
    <div class="register-card">
      <div class="card-header">
        <div class="card-logo">
          <span class="logo-emoji">📝</span>
        </div>
        <h2 class="card-title">加入 BookSwap</h2>
        <p class="card-sub">开启你的校园淘书之旅</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0" size="large">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" class="custom-input" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码（至少6位）" :prefix-icon="Lock" show-password class="custom-input" />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码" :prefix-icon="Lock" show-password class="custom-input" />
        </el-form-item>
        <el-form-item prop="phone">
          <el-input v-model="form.phone" placeholder="手机号" :prefix-icon="Phone" class="custom-input" />
        </el-form-item>
        <el-form-item>
          <button class="register-btn" :class="{ loading: loading }" @click.prevent="handleRegister" :disabled="loading">
            <span v-if="!loading">注 册</span>
            <span v-else>注册中...</span>
          </button>
        </el-form-item>
      </el-form>
      <div class="card-footer">
        已有账号？<router-link to="/login" class="link">立即登录 →</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, Phone } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { register } from '@/api'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '', password: '', confirmPassword: '', phone: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) { callback(new Error('两次输入的密码不一致')) }
  else { callback() }
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await register({ username: form.username, password: form.password, phone: form.phone })
    ElMessage.success('注册成功，请登录 🎉')
    router.push('/login')
  } catch (error) {
    ElMessage.error(error.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  display: flex; justify-content: center; align-items: center;
  min-height: calc(100vh - 200px);
  position: relative; overflow: hidden;
}

.register-bg-decor { position: absolute; inset: 0; pointer-events: none; }

.decor-circle { position: absolute; border-radius: 50%; opacity: 0.12; }
.decor-1 {
  width: 280px; height: 280px;
  background: var(--cyan);
  top: -60px; right: -60px;
  animation: float 6s ease-in-out infinite;
}
.decor-2 {
  width: 220px; height: 220px;
  background: var(--pink);
  bottom: -80px; left: -40px;
  animation: float 5s ease-in-out 1s infinite;
}
.decor-3 {
  width: 160px; height: 160px;
  background: var(--yellow);
  top: 30%; left: 5%;
  animation: float 7s ease-in-out 2s infinite;
}

.decor-float { position: absolute; font-size: 32px; animation: float 4s ease-in-out infinite; }
.decor-f1 { top: 10%; right: 12%; animation-delay: 0s; }
.decor-f2 { bottom: 15%; left: 12%; animation-delay: 1.5s; }
.decor-f3 { top: 50%; left: 8%; animation-delay: 0.8s; }

.register-card {
  width: 440px; padding: 44px 40px;
  background: rgba(255,255,255,0.9);
  backdrop-filter: blur(20px);
  border-radius: var(--radius-xl);
  border: 2px solid var(--border-color);
  box-shadow: var(--shadow-lg);
  position: relative; z-index: 1;
  animation: bounce-in 0.5s ease;
}

.card-header { text-align: center; margin-bottom: 32px; }

.card-logo {
  width: 64px; height: 64px;
  background: var(--gradient-cyan-mint);
  border-radius: 18px;
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 16px;
  box-shadow: 0 8px 24px rgba(6, 182, 212, 0.3);
  animation: float 3s ease-in-out infinite;
}

.logo-emoji { font-size: 30px; }

.card-title {
  font-size: 26px; font-weight: 800;
  background: var(--gradient-cyan-mint);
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

.register-btn {
  width: 100%; padding: 14px;
  background: var(--gradient-cyan-mint);
  color: #fff; border: none;
  border-radius: 14px;
  font-size: 16px; font-weight: 700;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(6, 182, 212, 0.3);
  letter-spacing: 4px;
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 28px rgba(6, 182, 212, 0.4);
}

.register-btn.loading { opacity: 0.7; cursor: not-allowed; }

.card-footer {
  text-align: center; font-size: 14px;
  color: var(--text-muted); margin-top: 24px;
}

.link { color: var(--cyan); font-weight: 700; cursor: pointer; transition: color 0.3s; }
.link:hover { color: var(--mint); }
</style>
