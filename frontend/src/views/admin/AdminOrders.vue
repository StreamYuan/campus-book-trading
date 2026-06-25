<template>
  <div class="admin-orders-page">
    <AdminNav />
    <div class="page-card">
      <h2 class="page-title">订单管理</h2>
      <div class="filter-bar">
        <el-select v-model="statusFilter" placeholder="订单状态" clearable style="width: 160px" @change="handleFilter">
          <el-option label="待付款" :value="0" />
          <el-option label="待发货" :value="1" />
          <el-option label="已发货" :value="2" />
          <el-option label="已收货" :value="3" />
          <el-option label="已完成" :value="4" />
          <el-option label="已取消" :value="5" />
        </el-select>
      </div>
      <el-table :data="orderList" v-loading="loading" border stripe style="width: 100%">
        <el-table-column prop="orderNo" label="订单编号" width="200" show-overflow-tooltip />
        <el-table-column label="图书" min-width="180">
          <template #default="{ row }">
            <div class="order-book">
              <img :src="getBookCoverUrl({ id: row.bookId, coverImg: row.bookCover })" class="order-book-cover" />
              <span>{{ row.bookName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="100">
          <template #default="{ row }">
            <span class="price-text">&yen;{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="买家" width="120">
          <template #default="{ row }">
            {{ row.buyerName }}
          </template>
        </el-table-column>
        <el-table-column label="卖家" width="120">
          <template #default="{ row }">
            {{ row.sellerName }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="170" />
      </el-table>
      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchOrders"
          @current-change="fetchOrders"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminGetOrderList } from '@/api'
import { getBookCoverUrl } from '@/utils/image'
import AdminNav from '@/components/AdminNav.vue'

const loading = ref(false)
const orderList = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const statusFilter = ref('')

function getStatusType(status) {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: '', 4: '', 5: 'danger' }
  return map[status] || 'info'
}

function getStatusText(status) {
  const map = { 0: '待付款', 1: '待发货', 2: '已发货', 3: '已收货', 4: '已完成', 5: '已取消' }
  return map[status] || '未知'
}

async function fetchOrders() {
  loading.value = true
  try {
    const params = { page: page.value, size: pageSize.value }
    if (statusFilter.value !== '' && statusFilter.value !== null) params.status = statusFilter.value
    const res = await adminGetOrderList(params)
    orderList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取订单列表失败', error)
  } finally {
    loading.value = false
  }
}

function handleFilter() {
  page.value = 1
  fetchOrders()
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.admin-orders-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-card {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  border-radius: var(--radius-xl);
  padding: 28px;
  border: 2px solid var(--border-color);
  box-shadow: var(--shadow-md);
}

.page-title {
  font-size: 24px; font-weight: 800;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 20px;
}

.filter-bar {
  margin-bottom: 20px;
}

.order-book {
  display: flex;
  align-items: center;
  gap: 10px;
}

.order-book-cover {
  width: 45px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
}

.price-text {
  color: #f56c6c;
  font-weight: 600;
}

.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
