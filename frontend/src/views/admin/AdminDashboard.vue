<template>
  <div class="dashboard-page">
    <AdminNav />
    <h2 class="page-title">管理员仪表盘</h2>
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon user-icon">
              <el-icon :size="32"><User /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ statistics.totalUsers || 0 }}</p>
              <p class="stat-label">用户总数</p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon book-icon">
              <el-icon :size="32"><Notebook /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ statistics.totalBooks || 0 }}</p>
              <p class="stat-label">图书总数</p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon order-icon">
              <el-icon :size="32"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ statistics.totalOrders || 0 }}</p>
              <p class="stat-label">订单总数</p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon deal-icon">
              <el-icon :size="32"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ statistics.todayDealCount || 0 }}</p>
              <p class="stat-label">今日成交量</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" class="stat-row">
      <el-col :span="12">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon amount-icon">
              <el-icon :size="32"><Money /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">&yen;{{ (statistics.totalAmount || 0).toFixed(2) }}</p>
              <p class="stat-label">总交易金额</p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon today-amount-icon">
              <el-icon :size="32"><Coin /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">&yen;{{ (statistics.todayAmount || 0).toFixed(2) }}</p>
              <p class="stat-label">今日交易金额</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <span>数据概览</span>
          </template>
          <div class="chart-placeholder">
            <el-icon :size="48"><DataAnalysis /></el-icon>
            <p>图表区域（可接入 ECharts 等图表库）</p>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { User, Notebook, Document, TrendCharts, DataAnalysis, Money, Coin } from '@element-plus/icons-vue'
import { adminGetStatistics } from '@/api'
import AdminNav from '@/components/AdminNav.vue'

const statistics = reactive({
  totalUsers: 0,
  totalBooks: 0,
  totalOrders: 0,
  totalAmount: 0,
  todayDealCount: 0,
  todayAmount: 0
})

async function fetchStatistics() {
  try {
    const res = await adminGetStatistics()
    if (res.data) {
      Object.assign(statistics, res.data)
    }
  } catch (error) {
    console.error('获取统计数据失败', error)
  }
}

onMounted(() => {
  fetchStatistics()
})
</script>

<style scoped>
.dashboard-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #333;
  margin-bottom: 24px;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: var(--radius-md);
  border: 2px solid var(--border-color);
  transition: all 0.3s ease;
}
.stat-card:hover { box-shadow: var(--shadow-md); border-color: var(--purple-light); transform: translateY(-2px); }

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.user-icon {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.book-icon {
  background: linear-gradient(135deg, #f093fb, #f5576c);
}

.order-icon {
  background: linear-gradient(135deg, #4facfe, #00f2fe);
}

.deal-icon {
  background: linear-gradient(135deg, #43e97b, #38f9d7);
}

.amount-icon {
  background: linear-gradient(135deg, #fa709a, #fee140);
}

.today-amount-icon {
  background: linear-gradient(135deg, #a18cd1, #fbc2eb);
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 4px;
}

.chart-row {
  margin-top: 20px;
}

.chart-card {
  border-radius: 12px;
}

.chart-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #c0c4cc;
}

.chart-placeholder p {
  margin-top: 12px;
  font-size: 14px;
}
</style>
