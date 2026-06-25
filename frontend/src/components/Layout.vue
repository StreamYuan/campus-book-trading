<template>
  <div class="layout-wrapper">
    <header class="layout-header">
      <div class="header-inner">
        <div class="logo" @click="$router.push('/home')">
          <div class="logo-icon">
            <span class="logo-emoji">📚</span>
          </div>
          <div class="logo-text-group">
            <span class="logo-title">BookSwap</span>
            <span class="logo-subtitle">校园二手书</span>
          </div>
        </div>

        <div class="header-center">
          <div class="nav-links">
            <a class="nav-link active" @click="$router.push('/home')">
              <span class="nav-icon">🏠</span> 首页
            </a>
            <a class="nav-link" @click="$router.push('/home')">
              <span class="nav-icon">🔄</span> 互换
            </a>
            <a class="nav-link" @click="$router.push('/wanted')">
              <span class="nav-icon">📢</span> 求购
            </a>
            <a class="nav-link" @click="$router.push('/user/messages')" v-if="isLoggedIn">
              <span class="nav-icon">💬</span> 闲聊
              <span class="nav-badge" v-if="unreadCount > 0">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
            </a>
            <a class="nav-link admin-link" @click="$router.push('/admin/dashboard')" v-if="isAdmin">
              <span class="nav-icon">⚙️</span> 管理
            </a>
          </div>
          <div class="header-search" v-if="$route.path === '/home'">
            <el-input
              v-model="searchKeyword"
              placeholder="搜一搜你想要的书籍..."
              :prefix-icon="Search"
              class="search-input"
              size="large"
              @keyup.enter="handleSearch"
            />
          </div>
        </div>

        <div class="header-actions">
          <button class="btn-publish" @click="$router.push('/book/publish')" v-if="isLoggedIn">
            <span class="btn-publish-icon">✏️</span>
            <span>发布</span>
          </button>
          <template v-if="!isLoggedIn">
            <button class="btn-outline" @click="$router.push('/login')">登录</button>
            <button class="btn-gradient" @click="$router.push('/register')">注册</button>
          </template>
          <template v-else>
            <el-dropdown @command="handleCommand" trigger="click">
              <div class="user-chip">
                <el-avatar :size="34" :src="userInfo.avatar" class="user-avatar" />
                <span class="user-name">{{ userInfo.nickname || userInfo.username }}</span>
                <span class="user-arrow">▾</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <span class="menu-icon">👤</span> 个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="address">
                    <span class="menu-icon">📍</span> 收货地址
                  </el-dropdown-item>
                  <el-dropdown-item command="orders">
                    <span class="menu-icon">📦</span> 我的订单
                  </el-dropdown-item>
                  <el-dropdown-item command="books">
                    <span class="menu-icon">📖</span> 我的图书
                  </el-dropdown-item>
                  <el-dropdown-item command="collects">
                    <span class="menu-icon">⭐</span> 我的收藏
                  </el-dropdown-item>
                  <el-dropdown-item command="messages">
                    <span class="menu-icon">💬</span> 消息中心
                    <el-badge v-if="unreadCount > 0" :value="unreadCount" class="msg-badge" />
                  </el-dropdown-item>
                  <el-dropdown-item command="dashboard" v-if="isAdmin" divided>
                    <span class="menu-icon">⚙️</span> 管理员后台
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <span class="menu-icon">🚪</span> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </div>
      </div>
    </header>

    <main class="layout-main">
      <router-view />
    </main>

    <footer class="layout-footer">
      <div class="footer-inner">
        <div class="footer-brand">
          <span class="footer-emoji">📚</span>
          <span class="footer-name">BookSwap 校园二手书</span>
        </div>
        <p class="footer-slogan">让每一本书找到新的主人 ✨</p>
        <p class="footer-copy">© 2024 BookSwap · 知识在校园中流转</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter, useRoute } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { getUnreadCount } from '@/api'

const store = useStore()
const router = useRouter()
const route = useRoute()

const searchKeyword = ref('')
const unreadCount = ref(0)

let pollTimer = null

const isLoggedIn = computed(() => store.state.isLoggedIn)
const userInfo = computed(() => store.state.userInfo)
const isAdmin = computed(() => store.getters.isAdmin)

async function fetchUnreadCount() {
  if (!isLoggedIn.value) return
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data || 0
  } catch (e) {}
}

function startPolling() {
  stopPolling()
  fetchUnreadCount()
  pollTimer = setInterval(fetchUnreadCount, 10000)
}

function stopPolling() {
  if (pollTimer) { clearInterval(pollTimer); pollTimer = null }
}

onMounted(() => { if (isLoggedIn.value) startPolling() })
onUnmounted(() => { stopPolling() })

function handleSearch() {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/home', query: { keyword: searchKeyword.value.trim() } })
  }
}

function handleCommand(command) {
  const routes = {
    profile: '/user/profile', address: '/user/address', orders: '/user/orders',
    books: '/user/books', collects: '/user/collects', messages: '/user/messages',
    dashboard: '/admin/dashboard'
  }
  if (command === 'logout') { store.dispatch('logout'); router.push('/home') }
  else if (routes[command]) router.push(routes[command])
}
</script>

<style scoped>
.layout-wrapper {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* ===== Header ===== */
.layout-header {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px) saturate(180%);
  border-bottom: 2px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 1000;
  padding: 0 24px;
  height: 64px;
}

.header-inner {
  max-width: 1280px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  gap: 24px;
}

/* Logo */
.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
}

.logo-icon {
  width: 42px;
  height: 42px;
  background: var(--gradient-pink-purple);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(255, 107, 157, 0.3);
  animation: float 3s ease-in-out infinite;
}

.logo-emoji {
  font-size: 22px;
}

.logo-text-group {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.logo-title {
  font-size: 18px;
  font-weight: 800;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.logo-subtitle {
  font-size: 11px;
  color: var(--text-muted);
  font-weight: 500;
}

/* Nav */
.header-center {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 20px;
}

.nav-links {
  display: flex;
  gap: 4px;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.nav-link:hover {
  color: var(--purple);
  background: var(--purple-bg);
}

.nav-link.active {
  color: #fff;
  background: var(--gradient-pink-purple);
  box-shadow: var(--shadow-pink);
}

.nav-link.admin-link {
  background: rgba(251, 191, 36, 0.15);
  color: #d97706;
}
.nav-link.admin-link:hover {
  background: var(--gradient-yellow-orange);
  color: #fff;
}

.nav-icon {
  font-size: 16px;
}

.nav-badge {
  position: absolute;
  top: -4px;
  right: -2px;
  background: var(--gradient-yellow-orange);
  color: #fff;
  font-size: 10px;
  font-weight: 700;
  padding: 2px 6px;
  border-radius: 10px;
  min-width: 18px;
  text-align: center;
  animation: bounce-in 0.4s ease;
}

.header-search {
  flex: 1;
  max-width: 320px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 24px !important;
  background: var(--bg-secondary) !important;
  border: 2px solid transparent !important;
  transition: all 0.3s ease !important;
}

.search-input :deep(.el-input__wrapper:hover) {
  border-color: var(--purple-light) !important;
}

.search-input :deep(.el-input__wrapper.is-focus) {
  border-color: var(--purple) !important;
  background: #fff !important;
  box-shadow: 0 0 0 4px rgba(168, 85, 247, 0.1) !important;
}

/* Actions */
.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.btn-publish {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  background: var(--gradient-yellow-orange);
  color: #fff;
  border: none;
  border-radius: 24px;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(251, 191, 36, 0.3);
}

.btn-publish:hover {
  transform: translateY(-2px) scale(1.03);
  box-shadow: 0 6px 20px rgba(251, 191, 36, 0.4);
}

.btn-publish-icon {
  font-size: 16px;
}

.btn-outline {
  padding: 8px 20px;
  background: transparent;
  color: var(--purple);
  border: 2px solid var(--purple-light);
  border-radius: 24px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-outline:hover {
  background: var(--purple-bg);
  border-color: var(--purple);
}

.btn-gradient {
  padding: 8px 20px;
  background: var(--gradient-pink-purple);
  color: #fff;
  border: none;
  border-radius: 24px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: var(--shadow-pink);
}

.btn-gradient:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 107, 157, 0.35);
}

/* User Chip */
.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 16px 4px 4px;
  background: var(--bg-secondary);
  border-radius: 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.user-chip:hover {
  border-color: var(--purple-light);
  background: #fff;
  box-shadow: var(--shadow-sm);
}

.user-avatar {
  border: 2px solid var(--purple-light);
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.user-arrow {
  font-size: 10px;
  color: var(--text-muted);
}

.menu-icon {
  margin-right: 4px;
}

.msg-badge {
  margin-left: 6px;
}

/* ===== Main ===== */
.layout-main {
  flex: 1;
  max-width: 1280px;
  width: 100%;
  margin: 0 auto;
  padding: 24px;
}

/* ===== Footer ===== */
.layout-footer {
  background: linear-gradient(180deg, rgba(255,255,255,0) 0%, rgba(255,255,255,0.9) 30%);
  border-top: 2px solid var(--border-color);
  padding: 32px 24px;
}

.footer-inner {
  max-width: 1280px;
  margin: 0 auto;
  text-align: center;
}

.footer-brand {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 8px;
}

.footer-emoji {
  font-size: 24px;
  animation: float 3s ease-in-out infinite;
}

.footer-name {
  font-size: 16px;
  font-weight: 700;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.footer-slogan {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.footer-copy {
  font-size: 12px;
  color: var(--text-muted);
}
</style>
