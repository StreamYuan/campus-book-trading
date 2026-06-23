<template>
  <el-container class="layout-container">
    <el-header class="layout-header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/home')">
          <el-icon :size="28"><Reading /></el-icon>
          <span class="logo-text">校园二手书交易平台</span>
        </div>
        <div class="header-search" v-if="$route.path === '/home'">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索图书..."
            :prefix-icon="Search"
            class="search-input"
            @keyup.enter="handleSearch"
          />
        </div>
        <div class="header-actions">
          <el-button type="primary" @click="$router.push('/book/publish')" v-if="isLoggedIn">
            <el-icon><Plus /></el-icon>
            发布图书
          </el-button>
          <template v-if="!isLoggedIn">
            <el-button @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" @click="$router.push('/register')">注册</el-button>
          </template>
          <template v-else>
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <el-avatar :size="36" :src="userInfo.avatar" />
                <span class="username">{{ userInfo.nickname || userInfo.username }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="address">
                    <el-icon><Location /></el-icon>
                    收货地址
                  </el-dropdown-item>
                  <el-dropdown-item command="orders">
                    <el-icon><Document /></el-icon>
                    我的订单
                  </el-dropdown-item>
                  <el-dropdown-item command="books">
                    <el-icon><Notebook /></el-icon>
                    我的图书
                  </el-dropdown-item>
                  <el-dropdown-item command="collects">
                    <el-icon><Star /></el-icon>
                    我的收藏
                  </el-dropdown-item>
                  <el-dropdown-item command="messages">
                    <el-icon><Message /></el-icon>
                    消息中心
                    <el-badge v-if="unreadCount > 0" :value="unreadCount" class="msg-badge" />
                  </el-dropdown-item>
                  <el-dropdown-item command="dashboard" v-if="isAdmin" divided>
                    <el-icon><Setting /></el-icon>
                    管理员后台
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </div>
      </div>
    </el-header>
    <el-main class="layout-main">
      <router-view />
    </el-main>
    <el-footer class="layout-footer">
      <div class="footer-content">
        <p>&copy; 2024 校园二手书交易平台 - 让知识在校园中流转</p>
      </div>
    </el-footer>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter, useRoute } from 'vue-router'
import {
  Reading, Search, Plus, ArrowDown, User, Document, Notebook,
  Star, Message, Setting, SwitchButton, Location
} from '@element-plus/icons-vue'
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
  } catch (e) {
    // ignore
  }
}

function startPolling() {
  stopPolling()
  fetchUnreadCount()
  pollTimer = setInterval(fetchUnreadCount, 10000)
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

onMounted(() => {
  if (isLoggedIn.value) {
    startPolling()
  }
})

onUnmounted(() => {
  stopPolling()
})

function handleSearch() {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/home', query: { keyword: searchKeyword.value.trim() } })
  }
}

function handleCommand(command) {
  switch (command) {
    case 'profile':
      router.push('/user/profile')
      break
    case 'address':
      router.push('/user/address')
      break
    case 'orders':
      router.push('/user/orders')
      break
    case 'books':
      router.push('/user/books')
      break
    case 'collects':
      router.push('/user/collects')
      break
    case 'messages':
      router.push('/user/messages')
      break
    case 'dashboard':
      router.push('/admin/dashboard')
      break
    case 'logout':
      store.dispatch('logout')
      router.push('/home')
      break
  }
}
</script>

<style scoped>
.layout-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.layout-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;
  padding: 0 20px;
  height: 60px;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #409eff;
  flex-shrink: 0;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: #333;
}

.header-search {
  flex: 1;
  max-width: 400px;
  margin: 0 40px;
}

.search-input {
  width: 100%;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.username {
  font-size: 14px;
  color: #333;
}

.layout-main {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 20px;
}

.layout-footer {
  background: #fff;
  border-top: 1px solid #ebeef5;
  padding: 20px;
  text-align: center;
  color: #999;
  font-size: 13px;
}

.msg-badge {
  margin-left: 6px;
}
</style>
