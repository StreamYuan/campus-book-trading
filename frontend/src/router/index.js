import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/components/Layout.vue'

const routes = [
  {
    path: '/',
    component: Layout,
    redirect: '/home',
    children: [
      {
        path: '/home',
        name: 'Home',
        component: () => import('@/views/Home.vue')
      },
      {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/Login.vue')
      },
      {
        path: '/register',
        name: 'Register',
        component: () => import('@/views/Register.vue')
      },
      {
        path: '/book/detail/:id',
        name: 'BookDetail',
        component: () => import('@/views/BookDetail.vue')
      },
      {
        path: '/book/publish',
        name: 'PublishBook',
        component: () => import('@/views/PublishBook.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: '/user/profile',
        name: 'UserProfile',
        component: () => import('@/views/UserProfile.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: '/user/address',
        name: 'Address',
        component: () => import('@/views/Address.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: '/user/orders',
        name: 'MyOrders',
        component: () => import('@/views/MyOrders.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: '/user/books',
        name: 'MyBooks',
        component: () => import('@/views/MyBooks.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: '/user/collects',
        name: 'MyCollects',
        component: () => import('@/views/MyCollects.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: '/user/messages',
        name: 'Messages',
        component: () => import('@/views/Messages.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: '/wanted',
        name: 'Wanted',
        component: () => import('@/views/Wanted.vue')
      },
      {
        path: '/admin/dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/AdminDashboard.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: '/admin/users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/AdminUsers.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: '/admin/books',
        name: 'AdminBooks',
        component: () => import('@/views/admin/AdminBooks.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: '/admin/orders',
        name: 'AdminOrders',
        component: () => import('@/views/admin/AdminOrders.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: '/admin/categories',
        name: 'AdminCategories',
        component: () => import('@/views/admin/AdminCategories.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }

  if (to.meta.requiresAdmin && userInfo.role !== 1) {
    next('/home')
    return
  }

  next()
})

export default router
