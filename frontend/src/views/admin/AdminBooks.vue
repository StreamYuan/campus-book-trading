<template>
  <div class="admin-books-page">
    <AdminNav />
    <div class="page-card">
      <h2 class="page-title">图书审核</h2>
      <div class="filter-bar">
        <el-select v-model="statusFilter" placeholder="按状态筛选" clearable style="width: 160px" @change="handleFilter">
          <el-option label="待审核" :value="0" />
          <el-option label="已上架" :value="1" />
          <el-option label="已售出" :value="2" />
          <el-option label="已下架" :value="3" />
        </el-select>
      </div>
      <el-table :data="bookList" v-loading="loading" border stripe style="width: 100%">
        <el-table-column label="封面" width="80">
          <template #default="{ row }">
            <img :src="getBookCoverUrl(row)" class="book-cover-thumb" />
          </template>
        </el-table-column>
        <el-table-column prop="bookName" label="书名" min-width="180" show-overflow-tooltip />
        <el-table-column prop="author" label="作者" width="120" />
        <el-table-column prop="isbn" label="ISBN" width="140" />
        <el-table-column label="售价" width="100">
          <template #default="{ row }">
            <span class="price-text">&yen;{{ row.sellPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sellerName" label="发布者" width="120" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" size="small" @click="handleAudit(row, 1)">通过</el-button>
              <el-button type="danger" size="small" @click="handleAudit(row, 2)">拒绝</el-button>
            </template>
            <span v-else class="audited-text">已审核</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchBooks"
          @current-change="fetchBooks"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminGetBookList, adminAuditBook } from '@/api'
import { getBookCoverUrl } from '@/utils/image'
import AdminNav from '@/components/AdminNav.vue'

const loading = ref(false)
const bookList = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const statusFilter = ref('')

function getStatusType(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
  return map[status] || 'info'
}

function getStatusText(status) {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已下架' }
  return map[status] || '未知'
}

async function fetchBooks() {
  loading.value = true
  try {
    const params = { page: page.value, size: pageSize.value }
    if (statusFilter.value !== '' && statusFilter.value !== null) params.status = statusFilter.value
    const res = await adminGetBookList(params)
    bookList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取图书列表失败', error)
  } finally {
    loading.value = false
  }
}

function handleFilter() {
  page.value = 1
  fetchBooks()
}

async function handleAudit(row, status) {
  const actionText = status === 1 ? '通过' : '拒绝'
  try {
    await ElMessageBox.confirm(`确认${actionText}《${row.bookName}》的审核？`, `确认${actionText}`, {
      confirmButtonText: '确认',
      type: status === 1 ? 'success' : 'warning'
    })
    await adminAuditBook(row.id, { status })
    ElMessage.success(`已${actionText}`)
    fetchBooks()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

onMounted(() => {
  fetchBooks()
})
</script>

<style scoped>
.admin-books-page {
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
  margin-bottom: 16px;
}
.book-cover-thumb {
  width: 45px; height: 60px;
  object-fit: cover;
  border-radius: 8px;
}

.price-text { font-weight: 700; background: var(--gradient-pink-purple); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text; }

.audited-text {
  color: #c0c4cc;
  font-size: 13px;
}

.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
