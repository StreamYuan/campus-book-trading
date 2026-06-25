<template>
  <div class="orders-page">
    <div class="orders-card">
      <h2 class="orders-title">我的订单</h2>
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="我买的" name="buyer" />
        <el-tab-pane label="我卖的" name="seller" />
      </el-tabs>
      <el-table :data="orderList" v-loading="loading" border stripe style="width: 100%">
        <el-table-column prop="id" label="订单编号" width="100" />
        <el-table-column label="图书" min-width="180">
          <template #default="{ row }">
            <div class="order-book">
              <img :src="row.bookCover || defaultCover" class="order-book-cover" />
              <span>{{ row.bookName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="100">
          <template #default="{ row }">
            <span class="price-text">&yen;{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="交易对方" width="120">
          <template #default="{ row }">
            {{ activeTab === 'buyer' ? row.sellerName : row.buyerName }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="activeTab === 'buyer' && row.status === 0"
              type="primary"
              size="small"
              @click="handlePay(row)"
            >
              支付
            </el-button>
            <el-button
              v-if="activeTab === 'seller' && row.status === 1"
              type="success"
              size="small"
              @click="handleShip(row)"
            >
              发货
            </el-button>
            <el-button
              v-if="activeTab === 'buyer' && row.status === 2"
              type="success"
              size="small"
              @click="handleConfirm(row)"
            >
              确认收货
            </el-button>
            <el-button
              v-if="activeTab === 'buyer' && row.status === 3"
              type="primary"
              size="small"
              @click="handleComplete(row)"
            >
              完成交易
            </el-button>
            <el-button
              v-if="activeTab === 'buyer' && (row.status === 2 || row.status === 3)"
              type="warning"
              size="small"
              @click="handleRefund(row)"
            >
              申请退款
            </el-button>
            <el-button
              v-if="row.status === 0"
              type="danger"
              size="small"
              @click="handleCancel(row)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <PaymentDialog v-model="showPayment" :order-id="payingOrder?.id" :amount="payingOrder?.amount" @success="onPaymentSuccess" />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyOrders, payOrder, shipOrder, confirmOrder, cancelOrder, completeOrder, refundOrder } from '@/api'
import PaymentDialog from '@/components/PaymentDialog.vue'

const activeTab = ref('buyer')
const loading = ref(false)
const orderList = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjAiIGhlaWdodD0iODAiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+PHJlY3Qgd2lkdGg9IjYwIiBoZWlnaHQ9IjgwIiBmaWxsPSIjZjBmMmY1Ii8+PHRleHQgeD0iMzAiIHk9IjQwIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjYzBjNGNjIiBmb250LXNpemU9IjEwIj7mmoLml6A8L3RleHQ+PC9zdmc+'
const showPayment = ref(false)
const payingOrder = ref(null)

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
    const res = await getMyOrders({ page: page.value, size: pageSize.value, role: activeTab.value })
    orderList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取订单列表失败', error)
  } finally {
    loading.value = false
  }
}

function handleTabChange() {
  page.value = 1
  fetchOrders()
}

async function handlePay(row) {
  payingOrder.value = row
  showPayment.value = true
}

async function onPaymentSuccess({ orderId }) {
  try {
    await payOrder(orderId)
    ElMessage.success('支付成功')
    showPayment.value = false
    fetchOrders()
  } catch (error) {
    ElMessage.error(error.message || '支付失败')
  }
}

async function handleShip(row) {
  try {
    await ElMessageBox.confirm('确认已发货？', '确认发货', { confirmButtonText: '确认', type: 'info' })
    await shipOrder(row.id)
    ElMessage.success('发货成功')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

async function handleConfirm(row) {
  try {
    await ElMessageBox.confirm('确认已收到货物？', '确认收货', { confirmButtonText: '确认', type: 'info' })
    await confirmOrder(row.id)
    ElMessage.success('确认收货成功')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm('确认取消该订单？', '取消订单', {
      confirmButtonText: '确认取消',
      cancelButtonText: '再想想',
      type: 'warning'
    })
    await cancelOrder(row.id)
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '取消失败')
    }
  }
}

async function handleComplete(row) {
  try {
    await ElMessageBox.confirm('确认交易完成？双方信用分将+10', '完成交易', {
      confirmButtonText: '确认完成',
      type: 'success'
    })
    await completeOrder(row.id)
    ElMessage.success('交易完成，信用分+10')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

async function handleRefund(row) {
  try {
    await ElMessageBox.confirm('申请退款将扣除双方信用分，确认？', '申请退款', {
      confirmButtonText: '确认退款',
      type: 'warning'
    })
    await refundOrder(row.id)
    ElMessage.success('退款成功，图书已恢复上架')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '退款失败')
    }
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.orders-page { max-width: 1100px; margin: 0 auto; }

.orders-card {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  border-radius: var(--radius-xl);
  padding: 28px;
  border: 2px solid var(--border-color);
  box-shadow: var(--shadow-md);
}

.orders-title {
  font-size: 24px; font-weight: 800;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 20px;
}

.order-book { display: flex; align-items: center; gap: 10px; }
.order-book-cover { width: 45px; height: 60px; object-fit: cover; border-radius: 8px; }
.price-text { font-weight: 700; background: var(--gradient-pink-purple); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text; }
.pagination-wrap { margin-top: 24px; display: flex; justify-content: center; }
</style>
