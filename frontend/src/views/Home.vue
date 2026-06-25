<template>
  <div class="home-page">
    <div class="home-layout">
      <aside class="sidebar">
        <div class="sidebar-card sticker-border">
          <div class="sidebar-card-header">
            <span class="sidebar-icon">📂</span>
            <h3 class="sidebar-title">图书分类</h3>
          </div>
          <div class="category-list">
            <div
              class="category-chip"
              :class="{ active: categoryId === '' }"
              @click="handleCategorySelect('')"
            >
              <span class="chip-emoji">📚</span> 全部
            </div>
            <div
              v-for="cat in categories"
              :key="cat.id"
              class="category-chip"
              :class="{ active: categoryId === String(cat.id) }"
              @click="handleCategorySelect(String(cat.id))"
            >
              <span class="chip-emoji">{{ getCatEmoji(cat.id) }}</span>
              {{ cat.name }}
            </div>
          </div>
        </div>

        <div class="sidebar-card">
          <div class="sidebar-card-header">
            <span class="sidebar-icon">💰</span>
            <h3 class="sidebar-title">价格区间</h3>
          </div>
          <div class="price-filter">
            <el-input-number v-model="priceMin" :min="0" placeholder="最低" size="small" controls-position="right" />
            <span class="price-sep">—</span>
            <el-input-number v-model="priceMax" :min="0" placeholder="最高" size="small" controls-position="right" />
          </div>
        </div>

        <div class="sidebar-card">
          <div class="sidebar-card-header">
            <span class="sidebar-icon">✨</span>
            <h3 class="sidebar-title">成色</h3>
          </div>
          <el-select v-model="condition" placeholder="全部成色" clearable style="width: 100%" size="small">
            <el-option label="🆕 全新" value="全新" />
            <el-option label="🌟 几乎全新" value="几乎全新" />
            <el-option label="👍 良好" value="良好" />
            <el-option label="👌 一般" value="一般" />
            <el-option label="📝 较差" value="较差" />
          </el-select>
        </div>

        <button class="filter-btn" @click="handleFilter">
          <span>🔍</span> 筛选
        </button>
      </aside>

      <main class="main-content">
        <div class="content-header">
          <div class="header-banner">
            <div class="banner-text">
              <h2 class="banner-title">发现你的下一本好书 <span class="banner-sparkle">✨</span></h2>
              <p class="banner-sub">让闲置的书籍在校园里流转起来</p>
            </div>
            <div class="banner-mascot">
              <span class="mascot-book">📖</span>
              <span class="mascot-heart">💕</span>
              <span class="mascot-book2">📘</span>
            </div>
          </div>
          <div class="header-controls">
            <el-input
              v-model="keyword"
              placeholder="搜索书名、作者..."
              :prefix-icon="Search"
              clearable
              class="main-search"
              size="large"
              @keyup.enter="handleSearch"
            />
            <el-select v-model="sortType" placeholder="排序" class="sort-select" @change="handleSort">
              <el-option label="🕐 最新发布" value="time" />
              <el-option label="⬆️ 价格从低到高" value="price_asc" />
              <el-option label="⬇️ 价格从高到低" value="price_desc" />
              <el-option label="🔥 最热门" value="hot" />
            </el-select>
          </div>
        </div>

        <div class="book-grid" v-loading="loading">
          <div v-if="bookList.length === 0 && !loading" class="empty-state">
            <div class="empty-mascot">📭</div>
            <p>还没有找到你想要的书籍</p>
            <p class="empty-sub">去发布第一本书吧！</p>
          </div>
          <div
            v-for="(book, index) in bookList"
            :key="book.id"
            class="book-card hover-lift"
            :style="{ animationDelay: index * 0.05 + 's' }"
            @click="$router.push(`/book/detail/${book.id}`)"
          >
            <div class="book-cover">
              <img :src="getBookCoverUrl(book)" :alt="book.bookName" />
              <span class="condition-badge" :class="'quality-' + book.quality">
                {{ getQualityLabel(book.quality) }}
              </span>
              <div class="cover-shine"></div>
            </div>
            <div class="book-info">
              <h4 class="book-title" :title="book.bookName">{{ book.bookName }}</h4>
              <p class="book-author">✍️ {{ book.author || '未知作者' }}</p>
              <div class="book-price-row">
                <span class="price-current">¥{{ book.sellPrice }}</span>
                <span class="price-original" v-if="book.originalPrice">¥{{ book.originalPrice }}</span>
              </div>
              <div class="book-meta">
                <span class="meta-seller">👤 {{ book.sellerName }}</span>
                <span class="meta-views">👁️ {{ book.viewCount || 0 }}</span>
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
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { getBookList, getCategoryList } from '@/api'
import { getBookCoverUrl } from '@/utils/image'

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

function getCatEmoji(id) {
  const map = { 1: '📐', 2: '💻', 3: '⌨️', 4: '🔤', 5: '📝', 6: '📚', 7: '🔧', 8: '📰' }
  return map[id] || '📖'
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
    const params = { page: page.value, size: pageSize.value }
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

function handleSearch() { page.value = 1; fetchBooks() }
function handleSort() { page.value = 1; fetchBooks() }
function handleFilter() { page.value = 1; fetchBooks() }

watch(() => route.query.keyword, (val) => {
  if (val) { keyword.value = val; page.value = 1; fetchBooks() }
})

onMounted(() => {
  fetchCategories()
  if (route.query.keyword) keyword.value = route.query.keyword
  fetchBooks()
})
</script>

<style scoped>
.home-page { min-height: calc(100vh - 200px); }
.home-layout { display: flex; gap: 24px; }

/* ===== Sidebar ===== */
.sidebar { width: 240px; flex-shrink: 0; display: flex; flex-direction: column; gap: 14px; }

.sidebar-card {
  background: rgba(255,255,255,0.8);
  backdrop-filter: blur(12px);
  border-radius: var(--radius-md);
  padding: 18px;
  border: 2px solid var(--border-color);
  transition: all 0.3s ease;
}
.sidebar-card:hover { border-color: var(--purple-light); box-shadow: var(--shadow-sm); }

.sidebar-card-header {
  display: flex; align-items: center; gap: 8px; margin-bottom: 14px;
}
.sidebar-icon { font-size: 18px; }
.sidebar-title { font-size: 15px; font-weight: 700; color: var(--text-primary); }

.category-list { display: flex; flex-direction: column; gap: 6px; }

.category-chip {
  display: flex; align-items: center; gap: 6px;
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 13px; font-weight: 600;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.25s ease;
  background: transparent;
}
.category-chip:hover { background: var(--purple-bg); color: var(--purple); transform: translateX(4px); }
.category-chip.active {
  background: var(--gradient-pink-purple);
  color: #fff;
  box-shadow: var(--shadow-pink);
}
.chip-emoji { font-size: 16px; }

.price-filter { display: flex; align-items: center; gap: 8px; }
.price-filter :deep(.el-input-number) { width: 85px; }
.price-sep { color: var(--text-muted); font-weight: 600; }

.filter-btn {
  width: 100%; padding: 12px;
  background: var(--gradient-purple-cyan);
  color: #fff; border: none;
  border-radius: var(--radius-sm);
  font-size: 15px; font-weight: 700;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(168, 85, 247, 0.25);
  display: flex; align-items: center; justify-content: center; gap: 6px;
}
.filter-btn:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(168, 85, 247, 0.35); }

/* ===== Main ===== */
.main-content { flex: 1; min-width: 0; }

.content-header { margin-bottom: 24px; }

.header-banner {
  background: linear-gradient(135deg, rgba(255,107,157,0.08), rgba(168,85,247,0.08), rgba(6,182,212,0.06));
  border-radius: var(--radius-lg);
  padding: 24px 28px;
  margin-bottom: 18px;
  display: flex; justify-content: space-between; align-items: center;
  border: 2px dashed var(--purple-light);
}

.banner-title {
  font-size: 22px; font-weight: 800;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.banner-sparkle { animation: float 2s ease-in-out infinite; display: inline-block; }
.banner-sub { font-size: 14px; color: var(--text-secondary); margin-top: 4px; }

.banner-mascot { display: flex; gap: 8px; font-size: 36px; }
.mascot-book { animation: float 3s ease-in-out infinite; }
.mascot-heart { animation: float 3s ease-in-out 0.5s infinite; }
.mascot-book2 { animation: float 3s ease-in-out 1s infinite; }

.header-controls { display: flex; gap: 12px; align-items: center; }
.main-search { max-width: 420px; flex: 1; }
.main-search :deep(.el-input__wrapper) { border-radius: 24px !important; }
.sort-select { width: 180px; }

/* ===== Book Grid ===== */
.book-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.book-card {
  background: #fff;
  border-radius: var(--radius-md);
  overflow: hidden;
  cursor: pointer;
  border: 2px solid var(--border-color);
  animation: slide-up 0.5s ease both;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}
.book-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 32px rgba(168, 85, 247, 0.15);
  border-color: var(--purple-light);
}

.book-cover {
  position: relative;
  width: 100%;
  padding-top: 130%;
  overflow: hidden;
  background: linear-gradient(135deg, #fce4ec, #f3e5f5);
}
.book-cover img {
  position: absolute; top: 0; left: 0;
  width: 100%; height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}
.book-card:hover .book-cover img { transform: scale(1.06); }

.cover-shine {
  position: absolute; top: 0; left: -100%;
  width: 60%; height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.3), transparent);
  transform: skewX(-20deg);
  transition: left 0.6s ease;
}
.book-card:hover .cover-shine { left: 120%; }

.condition-badge {
  position: absolute; top: 10px; right: 10px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 11px; font-weight: 700;
  color: #fff;
  backdrop-filter: blur(8px);
}
.quality-1 { background: var(--gradient-cyan-mint); }
.quality-2 { background: linear-gradient(135deg, #06B6D4, #3B82F6); }
.quality-3 { background: var(--gradient-yellow-orange); }
.quality-4 { background: linear-gradient(135deg, #F97316, #EF4444); }
.quality-5 { background: linear-gradient(135deg, #EF4444, #991B1B); }

.book-info { padding: 14px; }
.book-title {
  font-size: 14px; font-weight: 700;
  color: var(--text-primary);
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
  margin-bottom: 4px;
}
.book-author { font-size: 12px; color: var(--text-muted); margin-bottom: 10px; }

.book-price-row {
  display: flex; align-items: baseline; gap: 8px; margin-bottom: 8px;
}
.price-current {
  font-size: 20px; font-weight: 800;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.price-original { font-size: 12px; color: var(--text-muted); text-decoration: line-through; }

.book-meta {
  display: flex; justify-content: space-between;
  font-size: 11px; color: var(--text-muted);
}

/* ===== Empty ===== */
.empty-state {
  grid-column: 1 / -1;
  text-align: center; padding: 80px 0;
  color: var(--text-muted);
}
.empty-mascot { font-size: 64px; margin-bottom: 16px; animation: float 3s ease-in-out infinite; }
.empty-sub { font-size: 13px; margin-top: 8px; }

.pagination-wrap { margin-top: 28px; display: flex; justify-content: center; }

@media (max-width: 1200px) { .book-grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 900px) {
  .home-layout { flex-direction: column; }
  .sidebar { width: 100%; flex-direction: row; flex-wrap: wrap; }
  .sidebar-card { flex: 1; min-width: 180px; }
  .book-grid { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 600px) { .book-grid { grid-template-columns: 1fr; } }
</style>
