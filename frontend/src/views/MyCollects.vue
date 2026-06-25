<template>
  <div class="collects-page">
    <div class="collects-card">
      <h2 class="collects-title">我的收藏</h2>
      <div class="book-grid" v-loading="loading">
        <div v-if="collectList.length === 0 && !loading" class="empty-state">
          <el-empty description="还没有收藏图书" />
        </div>
        <div v-for="item in collectList" :key="item.id" class="book-card">
          <div class="book-cover" @click="$router.push(`/book/detail/${item.id}`)">
            <img :src="getBookCoverUrl(item)" :alt="item.bookName" />
          </div>
          <div class="book-info">
            <h4 class="book-title" :title="item.bookName">{{ item.bookName }}</h4>
            <p class="book-price">&yen;{{ item.sellPrice }}</p>
            <div class="book-actions">
              <el-button size="small" @click="$router.push(`/book/detail/${item.id}`)">查看</el-button>
              <el-button size="small" type="danger" @click="handleRemoveCollect(item)">取消收藏</el-button>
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
          @size-change="fetchCollects"
          @current-change="fetchCollects"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyCollects, removeCollect } from '@/api'
import { proxyImageUrl, getBookCoverUrl } from '@/utils/image'

const loading = ref(false)
const collectList = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(12)

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjI2MCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMjAwIiBoZWlnaHQ9IjI2MCIgZmlsbD0iI2YwZjJmNSIvPjx0ZXh0IHg9IjEwMCIgeT0iMTMwIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjYzBjNGNjIiBmb250LXNpemU9IjE2Ij7mmoLml6DlsIHpnaI8L3RleHQ+PC9zdmc+'

async function fetchCollects() {
  loading.value = true
  try {
    const res = await getMyCollects({ page: page.value, size: pageSize.value })
    collectList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取收藏列表失败', error)
  } finally {
    loading.value = false
  }
}

async function handleRemoveCollect(item) {
  try {
    await ElMessageBox.confirm(`确认取消收藏《${item.bookName}》？`, '取消收藏', {
      confirmButtonText: '确认',
      type: 'warning'
    })
    await removeCollect(item.bookId)
    ElMessage.success('已取消收藏')
    fetchCollects()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

onMounted(() => {
  fetchCollects()
})
</script>

<style scoped>
.collects-page { max-width: 1100px; margin: 0 auto; }

.collects-card {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  border-radius: var(--radius-xl);
  padding: 28px;
  border: 2px solid var(--border-color);
  box-shadow: var(--shadow-md);
}

.collects-title {
  font-size: 24px; font-weight: 800;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 24px;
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

.book-info { padding: 12px; }
.book-title { font-size: 14px; font-weight: 700; color: var(--text-primary); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-bottom: 4px; }
.book-price { font-size: 16px; font-weight: 800; background: var(--gradient-pink-purple); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text; margin-bottom: 10px; }
.book-actions { display: flex; gap: 8px; }
.pagination-wrap { margin-top: 24px; display: flex; justify-content: center; }
.empty-state { grid-column: 1 / -1; padding: 60px 0; }

@media (max-width: 1000px) { .book-grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 700px) { .book-grid { grid-template-columns: repeat(2, 1fr); } }
</style>
