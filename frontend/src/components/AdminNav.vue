<template>
  <div class="admin-nav">
    <router-link to="/admin/dashboard" class="admin-nav-item" :class="{ active: $route.path === '/admin/dashboard' }">
      📊 数据概览
    </router-link>
    <router-link to="/admin/users" class="admin-nav-item" :class="{ active: $route.path === '/admin/users' }">
      👥 用户管理
    </router-link>
    <router-link to="/admin/books" class="admin-nav-item" :class="{ active: $route.path === '/admin/books' }">
      📖 图书审核
    </router-link>
    <router-link to="/admin/orders" class="admin-nav-item" :class="{ active: $route.path === '/admin/orders' }">
      📦 订单管理
    </router-link>
    <router-link to="/admin/categories" class="admin-nav-item" :class="{ active: $route.path === '/admin/categories' }">
      🏷️ 分类管理
    </router-link>
  </div>
</template>

<style scoped>
.admin-nav {
  display: flex;
  gap: 4px;
  margin-bottom: 24px;
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  border-radius: var(--radius-md);
  padding: 6px;
  border: 2px solid var(--border-color);
}

.admin-nav-item {
  padding: 10px 20px;
  border-radius: var(--radius-sm);
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
  text-decoration: none;
  transition: all 0.3s ease;
}

.admin-nav-item:hover {
  background: var(--purple-bg);
  color: var(--purple);
}

.admin-nav-item.active {
  background: var(--gradient-pink-purple);
  color: #fff;
}
</style>
