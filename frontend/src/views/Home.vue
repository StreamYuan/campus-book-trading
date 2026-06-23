<template>
  <div class="home-page">
    <div class="home-layout">
      <aside class="sidebar">
        <div class="sidebar-card">
          <h3 class="sidebar-title">图书分类</h3>
          <el-menu class="category-menu" @select="handleCategorySelect">
            <el-menu-item index="">
              <el-icon><Grid /></el-icon>
              <span>全部</span>
            </el-menu-item>
            <el-menu-item v-for="cat in categories" :key="cat.id" :index="String(cat.id)">
              <el-icon><Folder /></el-icon>
              <span>{{ cat.name }}</span>
            </el-menu-item>
          </el-menu>
        </div>
        <div class="sidebar-card">
          <h3 class="sidebar-title">价格区间</h3>
          <div class="price-filter">
            <el-input-number v-model="priceMin" :min="0" placeholder="最低价" size="small" controls-position="right" />
            <span class="price-sep">—</span>
            <el-input-number v-model="priceMax" :min="0" placeholder="最高价" size="small" controls-position="right" />
          </div>
        </div>
        <div class="sidebar-card">
          <h3 class="sidebar-title">成色</h3>
          <el-select v-model="condition" placeholder="全部成色" clearable style="width: 100%">
            <el-option label="全新" value="全新" />
            <el-option label="几乎全新" value="几乎全新" />
            <el-option label="良好" value="良好" />
            <el-option label="一般" value="一般" />
            <el-option label="较差" value="较差" />
          </el-select>
        </div>
        <el-button type="primary" class="filter-btn" @click="handleFilter">筛选</el-button>
      </aside>
      <main class="main-content">
        <div class="content-header">
          <el-input
            v-model="keyword"
            placeholder="搜索书名、作者..."
            :prefix-icon="Search"
            clearable
            class="main-search"
            @keyup.enter="handleSearch"
          />
          <el-select v-model="sortType" placeholder="排序" class="sort-select" @change="handleSort">
            <el-option label="最新发布" value="time" />
            <el-option label="价格从低到高" value="price_asc" />
            <el-option label="价格从高到低" value="price_desc" />
            <el-option label="最热门" value="hot" />
          </el-select>
        </div>
        <div class="book-grid" v-loading="loading">
          <div v-if="bookList.length === 0 && !loading" class="empty-state">
            <el-empty description="暂无图书" />
          </div>
          <div
            v-for="book in bookList"
            :key="book.id"
            class="book-card"
            @click="$router.push(`/book/detail/${book.id}`)"
          >
            <div class="book-cover">
              <img :src="getBookCoverUrl(book)" :alt="book.bookName" />
              <el-tag class="condition-tag" :type="getQualityType(book.quality)" size="small">
                {{ getQualityLabel(book.quality) }}
              </el-tag>
            </div>
            <div class="book-info">
              <h4 class="book-title" :title="book.bookName">{{ book.bookName }}</h4>
              <p class="book-author">{{ book.author }}</p>
              <div class="book-price">
                <span class="price-current">&yen;{{ book.sellPrice }}</span>
                <span class="price-original" v-if="book.originalPrice">&yen;{{ book.originalPrice }}</span>
              </div>
              <p class="book-seller">{{ book.sellerName }}</p>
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
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Search, Grid, Folder } from '@element-plus/icons-vue'
import { getBookList, getCategoryList } from '@/api'
import { proxyImageUrl, getBookCoverUrl } from '@/utils/image'

const route = useRoute()

const loading = ref(false)
const bookList = ref([])
const categories = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(12)
const keyword = ref('')
const categoryId = ref('')
const priceMin = ref(null)
const priceMax = ref(null)
const condition = ref('')
const sortType = ref('time')

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjI2MCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMjAwIiBoZWlnaHQ9IjI2MCIgZmlsbD0iI2YwZjJmNSIvPjx0ZXh0IHg9IjEwMCIgeT0iMTMwIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjYzBjNGNjIiBmb250LXNpemU9IjE2Ij7mmoLml6DlsIHpnaI8L3RleHQ+PC9zdmc+'

function getQualityType(quality) {
  const map = { 1: 'success', 2: '', 3: 'warning', 4: 'warning', 5: 'danger' }
  return map[quality] || 'info'
}

function getQualityLabel(quality) {
  const map = { 1: '全新', 2: '几乎全新', 3: '良好', 4: '一般', 5: '较差' }
  return map[quality] || '未知'
}

function getQualityValue(label) {
  const map = { '全新': 1, '几乎全新': 2, '良好': 3, '一般': 4, '较差': 5 }
  return map[label] || null
}

async function fetchBooks() {
  loading.value = true
  try {
    const params = {
      page: page.value,
      size: pageSize.value
    }
    if (keyword.value) params.keyword = keyword.value
    if (categoryId.value) params.categoryId = categoryId.value
    if (priceMin.value !== null && priceMin.value !== undefined) params.minPrice = priceMin.value
    if (priceMax.value !== null && priceMax.value !== undefined) params.maxPrice = priceMax.value
    if (condition.value) params.quality = getQualityValue(condition.value)
    if (sortType.value) params.sort = sortType.value

    const res = await getBookList(params)
    bookList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取图书列表失败', error)
  } finally {
    loading.value = false
  }
}

async function fetchCategories() {
  try {
    const res = await getCategoryList()
    categories.value = res.data || []
  } catch (error) {
    console.error('获取分类失败', error)
  }
}

function handleCategorySelect(index) {
  categoryId.value = index
  page.value = 1
  fetchBooks()
}

function handleSearch() {
  page.value = 1
  fetchBooks()
}

function handleSort() {
  page.value = 1
  fetchBooks()
}

function handleFilter() {
  page.value = 1
  fetchBooks()
}

watch(() => route.query.keyword, (val) => {
  if (val) {
    keyword.value = val
    page.value = 1
    fetchBooks()
  }
})

onMounted(() => {
  fetchCategories()
  if (route.query.keyword) {
    keyword.value = route.query.keyword
  }
  fetchBooks()
})
</script>

<style scoped>
.home-page {
  min-height: calc(100vh - 200px);
}

.home-layout {
  display: flex;
  gap: 20px;
}

.sidebar {
  width: 240px;
  flex-shrink: 0;
}

.sidebar-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.sidebar-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #333;
}

.category-menu {
  border-right: none;
}

.category-menu .el-menu-item {
  height: 40px;
  line-height: 40px;
}

.price-filter {
  display: flex;
  align-items: center;
  gap: 8px;
}

.price-filter .el-input-number {
  width: 90px;
}

.price-sep {
  color: #999;
}

.filter-btn {
  width: 100%;
  margin-top: 4px;
}

.main-content {
  flex: 1;
  min-width: 0;
}

.content-header {
  margin-bottom: 20px;
  display: flex;
  gap: 12px;
  align-items: center;
}

.main-search {
  max-width: 400px;
  flex: 1;
}

.sort-select {
  width: 160px;
}

.book-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.book-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.book-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
}

.book-cover {
  position: relative;
  width: 100%;
  padding-top: 130%;
  overflow: hidden;
  background: #f0f2f5;
}

.book-cover img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.condition-tag {
  position: absolute;
  top: 8px;
  right: 8px;
}

.book-info {
  padding: 12px;
}

.book-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
}

.book-author {
  font-size: 12px;
  color: #999;
  margin-bottom: 8px;
}

.book-price {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 4px;
}

.price-current {
  font-size: 18px;
  font-weight: 700;
  color: #f56c6c;
}

.price-original {
  font-size: 12px;
  color: #c0c4cc;
  text-decoration: line-through;
}

.book-seller {
  font-size: 12px;
  color: #999;
}

.pagination-wrap {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

.empty-state {
  grid-column: 1 / -1;
  padding: 60px 0;
}

@media (max-width: 1200px) {
  .book-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 900px) {
  .home-layout {
    flex-direction: column;
  }
  .sidebar {
    width: 100%;
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
  }
  .sidebar-card {
    flex: 1;
    min-width: 200px;
    margin-bottom: 0;
  }
  .book-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .book-grid {
    grid-template-columns: 1fr;
  }
}
</style>
