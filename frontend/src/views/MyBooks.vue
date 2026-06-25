<template>
  <div class="my-books-page">
    <div class="my-books-card">
      <div class="my-books-header">
        <h2>我的图书</h2>
        <el-button type="primary" @click="$router.push('/book/publish')">
          <el-icon><Plus /></el-icon>
          发布图书
        </el-button>
      </div>
      <div class="book-grid" v-loading="loading">
        <div v-if="bookList.length === 0 && !loading" class="empty-state">
          <el-empty description="还没有发布图书" />
        </div>
        <div v-for="book in bookList" :key="book.id" class="book-card">
          <div class="book-cover" @click="$router.push(`/book/detail/${book.id}`)">
            <img :src="getBookCoverUrl(book)" :alt="book.bookName" />
            <el-tag class="status-tag" :type="getStatusTagType(book.status)" size="small">
              {{ getStatusText(book.status) }}
            </el-tag>
          </div>
          <div class="book-info">
            <h4 class="book-title" :title="book.bookName">{{ book.bookName }}</h4>
            <p class="book-price">&yen;{{ book.sellPrice }}</p>
            <div class="book-actions">
              <el-button size="small" @click="$router.push(`/book/detail/${book.id}`)">查看</el-button>
              <el-button
                v-if="book.status === 1"
                size="small"
                type="warning"
                @click="handleToggleStatus(book, 3)"
              >
                下架
              </el-button>
              <el-button
                v-if="book.status === 3"
                size="small"
                type="success"
                @click="handleToggleStatus(book, 1)"
              >
                上架
              </el-button>
            </div>
          </div>
        </div>
      </div>
      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[12, 24, 36]"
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
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyBooks, updateBookStatus } from '@/api'
import { proxyImageUrl, getBookCoverUrl } from '@/utils/image'

const loading = ref(false)
const bookList = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(12)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjI2MCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMjAwIiBoZWlnaHQ9IjI2MCIgZmlsbD0iI2YwZjJmNSIvPjx0ZXh0IHg9IjEwMCIgeT0iMTMwIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjYzBjNGNjIiBmb250LXNpemU9IjE2Ij7mmoLml6DlsIHpnaI8L3RleHQ+PC9zdmc+'

function getStatusTagType(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'info', 3: 'info' }
  return map[status] || 'info'
}

function getStatusText(status) {
  const map = { 0: '待审核', 1: '已上架', 2: '已售出', 3: '已下架' }
  return map[status] || '未知'
}

async function fetchBooks() {
  loading.value = true
  try {
    const res = await getMyBooks({ page: page.value, size: pageSize.value })
    bookList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取我的图书失败', error)
  } finally {
    loading.value = false
  }
}

async function handleToggleStatus(book, status) {
  const actionText = status === 3 ? '下架' : '上架'
  try {
    await ElMessageBox.confirm(`确认${actionText}《${book.bookName}》？`, `确认${actionText}`, {
      confirmButtonText: '确认',
      type: 'info'
    })
    await updateBookStatus(book.id, status)
    ElMessage.success(`${actionText}成功`)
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
.my-books-page { max-width: 1100px; margin: 0 auto; }

.my-books-card {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  border-radius: var(--radius-xl);
  padding: 28px;
  border: 2px solid var(--border-color);
  box-shadow: var(--shadow-md);
}

.my-books-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.my-books-header h2 {
  font-size: 24px; font-weight: 800;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.book-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }

.book-card {
  background: #fff; border-radius: var(--radius-md); overflow: hidden;
  border: 2px solid var(--border-color);
  transition: all 0.3s ease;
}
.book-card:hover { box-shadow: var(--shadow-md); border-color: var(--purple-light); transform: translateY(-3px); }

.book-cover { position: relative; width: 100%; padding-top: 130%; overflow: hidden; background: linear-gradient(135deg, #fce4ec, #f3e5f5); cursor: pointer; }
.book-cover img { position: absolute; top: 0; left: 0; width: 100%; height: 100%; object-fit: cover; transition: transform 0.3s ease; }
.book-card:hover .book-cover img { transform: scale(1.05); }
.status-tag { position: absolute; top: 8px; right: 8px; }

.book-info { padding: 12px; }
.book-title { font-size: 14px; font-weight: 700; color: var(--text-primary); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-bottom: 4px; }
.book-price { font-size: 16px; font-weight: 800; background: var(--gradient-pink-purple); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text; margin-bottom: 10px; }
.book-actions { display: flex; gap: 8px; }
.pagination-wrap { margin-top: 24px; display: flex; justify-content: center; }
.empty-state { grid-column: 1 / -1; padding: 60px 0; }

@media (max-width: 1000px) { .book-grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 700px) { .book-grid { grid-template-columns: repeat(2, 1fr); } }
</style>
