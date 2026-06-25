<template>
  <div class="book-detail-page" v-loading="loading">
    <div class="detail-main" v-if="book">
      <div class="detail-left">
        <div class="cover-large">
          <img :src="getBookCoverUrl(book)" :alt="book.bookName" />
          <div class="cover-shine"></div>
        </div>
      </div>
      <div class="detail-right">
        <h1 class="book-name">{{ book.bookName }}</h1>
        <div class="book-meta">
          <div class="meta-item"><span class="meta-label">✍️ 作者：</span><span>{{ book.author }}</span></div>
          <div class="meta-item"><span class="meta-label">🏢 出版社：</span><span>{{ book.publisher || '未知' }}</span></div>
          <div class="meta-item"><span class="meta-label">🔢 ISBN：</span><span>{{ book.isbn || '未知' }}</span></div>
          <div class="meta-item"><span class="meta-label">📂 分类：</span><span>{{ book.categoryName || '未分类' }}</span></div>
          <div class="meta-item">
            <span class="meta-label">✨ 成色：</span>
            <span class="quality-badge" :class="'q-' + book.quality">{{ getQualityLabel(book.quality) }}</span>
          </div>
        </div>
        <div class="price-section">
          <span class="price-now">¥{{ book.sellPrice }}</span>
          <span class="price-ori" v-if="book.originalPrice">¥{{ book.originalPrice }}</span>
          <span class="price-discount" v-if="book.originalPrice && book.originalPrice > book.sellPrice">
            {{ Math.round((1 - book.sellPrice / book.originalPrice) * 100) }}% OFF
          </span>
        </div>
        <div class="seller-info">
          <el-avatar :size="44" :src="book.sellerAvatar" class="seller-avatar" />
          <div class="seller-detail">
            <p class="seller-name">👤 {{ book.sellerName }}</p>
            <p class="seller-time">发布于 {{ book.createTime }}</p>
          </div>
        </div>
        <div class="action-buttons">
          <button class="btn-buy" @click="handleBuy" :disabled="isOwner">
            <span>🛒</span> 立即购买
          </button>
          <button class="btn-collect" :class="{ collected: isCollected }" @click="handleCollect" :disabled="isOwner">
            <span>{{ isCollected ? '⭐' : '☆' }}</span> {{ isCollected ? '已收藏' : '收藏' }}
          </button>
          <button class="btn-contact" @click="handleContact" :disabled="isOwner">
            <span>💬</span> 联系卖家
          </button>
        </div>
      </div>
    </div>

    <div class="detail-description" v-if="book">
      <div class="section-header">
        <span class="section-icon">📖</span>
        <h3>图书描述</h3>
      </div>
      <p>{{ book.description || '暂无描述' }}</p>
    </div>

    <div class="comment-section" v-if="book">
      <div class="section-header">
        <span class="section-icon">💬</span>
        <h3>评论区</h3>
      </div>
      <div class="comment-form" v-if="isLoggedIn && !isOwner">
        <el-input
          v-model="commentContent" type="textarea" :rows="3"
          placeholder="写下你的评论..." maxlength="500" show-word-limit
          class="comment-input"
        />
        <button class="btn-comment" @click="handleAddComment" :disabled="commentLoading">
          {{ commentLoading ? '发送中...' : '发表评论 ✨' }}
        </button>
      </div>
      <div class="comment-list" v-if="comments.length > 0">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-header">
            <el-avatar :size="36" :src="comment.userAvatar" />
            <span class="comment-user">{{ comment.username }}</span>
            <span class="comment-time">{{ comment.createTime }}</span>
          </div>
          <p class="comment-content">{{ comment.content }}</p>
        </div>
      </div>
      <div v-else class="empty-comments">
        <span class="empty-icon">💭</span>
        <p>暂无评论，来发表第一条吧</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getBookDetail, getBookComments, addComment,
  addCollect, removeCollect, checkCollect, createOrder
} from '@/api'
import { getBookCoverUrl } from '@/utils/image'

const route = useRoute()
const router = useRouter()
const store = useStore()

const loading = ref(false)
const book = ref(null)
const comments = ref([])
const commentContent = ref('')
const commentLoading = ref(false)
const isCollected = ref(false)

const isLoggedIn = computed(() => store.state.isLoggedIn)
const userId = computed(() => store.getters.userId)
const isOwner = computed(() => book.value && userId.value === book.value.userId)

function getQualityLabel(quality) {
  const map = { 1: '全新', 2: '几乎全新', 3: '良好', 4: '一般', 5: '较差' }
  return map[quality] || '未知'
}

async function fetchBookDetail() {
  loading.value = true
  try {
    const res = await getBookDetail(route.params.id)
    book.value = res.data
    if (isLoggedIn.value && !isOwner.value) checkCollectStatus()
  } catch (error) { ElMessage.error('获取图书详情失败') }
  finally { loading.value = false }
}

async function fetchComments() {
  try { const res = await getBookComments(route.params.id); comments.value = res.data || [] }
  catch (error) { console.error('获取评论失败', error) }
}

async function checkCollectStatus() {
  try { const res = await checkCollect(route.params.id); isCollected.value = res.data }
  catch (error) { console.error('检查收藏状态失败', error) }
}

async function handleBuy() {
  if (!isLoggedIn.value) { router.push('/login'); return }
  try {
    await ElMessageBox.confirm(`确认购买《${book.value.bookName}》？`, '确认购买', { confirmButtonText: '确认', type: 'info' })
    await createOrder({ bookId: book.value.id })
    ElMessage.success('下单成功 🎉')
    router.push('/user/orders')
  } catch (error) { if (error !== 'cancel') ElMessage.error(error.message || '下单失败') }
}

async function handleCollect() {
  if (!isLoggedIn.value) { router.push('/login'); return }
  try {
    if (isCollected.value) { await removeCollect(book.value.id); isCollected.value = false; ElMessage.success('已取消收藏') }
    else { await addCollect(book.value.id); isCollected.value = true; ElMessage.success('收藏成功 ⭐') }
  } catch (error) { ElMessage.error(error.message || '操作失败') }
}

function handleContact() {
  if (!isLoggedIn.value) { router.push('/login'); return }
  router.push({ path: '/user/messages', query: { userId: book.value.userId, username: book.value.sellerName } })
}

async function handleAddComment() {
  if (!commentContent.value.trim()) { ElMessage.warning('请输入评论内容'); return }
  commentLoading.value = true
  try {
    await addComment({ bookId: book.value.id, content: commentContent.value.trim() })
    ElMessage.success('评论成功')
    commentContent.value = ''
    fetchComments()
  } catch (error) { ElMessage.error(error.message || '评论失败') }
  finally { commentLoading.value = false }
}

onMounted(() => { fetchBookDetail(); fetchComments() })
</script>

<style scoped>
.book-detail-page { max-width: 1000px; margin: 0 auto; }

.detail-main {
  display: flex; gap: 36px;
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  border-radius: var(--radius-xl);
  padding: 36px;
  border: 2px solid var(--border-color);
  box-shadow: var(--shadow-md);
}

.detail-left { width: 300px; flex-shrink: 0; }

.cover-large {
  width: 100%; padding-top: 135%;
  position: relative; border-radius: var(--radius-md);
  overflow: hidden;
  background: linear-gradient(135deg, #fce4ec, #f3e5f5);
  box-shadow: var(--shadow-lg);
}
.cover-large img {
  position: absolute; top: 0; left: 0;
  width: 100%; height: 100%; object-fit: cover;
}

.cover-shine {
  position: absolute; top: 0; left: -100%;
  width: 60%; height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.25), transparent);
  transform: skewX(-20deg);
  transition: left 0.8s ease;
}
.cover-large:hover .cover-shine { left: 120%; }

.detail-right { flex: 1; }

.book-name {
  font-size: 26px; font-weight: 800;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 20px;
}

.book-meta { margin-bottom: 20px; }
.meta-item { font-size: 14px; color: var(--text-secondary); margin-bottom: 8px; }
.meta-label { color: var(--text-muted); }

.quality-badge {
  display: inline-block; padding: 2px 12px;
  border-radius: 20px; font-size: 12px; font-weight: 700; color: #fff;
}
.q-1 { background: var(--gradient-cyan-mint); }
.q-2 { background: linear-gradient(135deg, #06B6D4, #3B82F6); }
.q-3 { background: var(--gradient-yellow-orange); }
.q-4 { background: linear-gradient(135deg, #F97316, #EF4444); }
.q-5 { background: linear-gradient(135deg, #EF4444, #991B1B); }

.price-section {
  display: flex; align-items: baseline; gap: 12px;
  padding: 18px 0; margin-bottom: 20px;
  border-top: 2px dashed var(--border-color);
  border-bottom: 2px dashed var(--border-color);
}
.price-now {
  font-size: 36px; font-weight: 800;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.price-ori { font-size: 16px; color: var(--text-muted); text-decoration: line-through; }
.price-discount {
  font-size: 13px; font-weight: 700;
  background: var(--gradient-yellow-orange);
  color: #fff; padding: 2px 10px; border-radius: 12px;
}

.seller-info { display: flex; align-items: center; gap: 12px; margin-bottom: 24px; }
.seller-avatar { border: 2px solid var(--purple-light); }
.seller-name { font-size: 15px; font-weight: 600; color: var(--text-primary); }
.seller-time { font-size: 12px; color: var(--text-muted); margin-top: 2px; }

.action-buttons { display: flex; gap: 12px; }

.btn-buy, .btn-collect, .btn-contact {
  display: flex; align-items: center; gap: 6px;
  padding: 12px 24px; border: none; border-radius: 14px;
  font-size: 15px; font-weight: 700; cursor: pointer;
  transition: all 0.3s ease;
}
.btn-buy {
  background: var(--gradient-pink-purple); color: #fff;
  box-shadow: var(--shadow-pink);
}
.btn-buy:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 8px 24px rgba(255,107,157,0.4); }
.btn-collect {
  background: var(--bg-secondary); color: var(--text-secondary);
  border: 2px solid var(--border-color);
}
.btn-collect.collected { background: var(--yellow-bg); border-color: var(--yellow); color: var(--yellow); }
.btn-collect:hover:not(:disabled) { border-color: var(--yellow); }
.btn-contact {
  background: var(--cyan-bg); color: var(--cyan);
  border: 2px solid var(--cyan-light);
}
.btn-contact:hover:not(:disabled) { background: var(--cyan); color: #fff; }
.btn-buy:disabled, .btn-collect:disabled, .btn-contact:disabled { opacity: 0.4; cursor: not-allowed; }

.detail-description, .comment-section {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  border-radius: var(--radius-xl);
  padding: 28px 32px;
  margin-top: 20px;
  border: 2px solid var(--border-color);
}

.section-header { display: flex; align-items: center; gap: 10px; margin-bottom: 16px; }
.section-icon { font-size: 22px; }
.section-header h3 { font-size: 18px; font-weight: 700; color: var(--text-primary); }

.detail-description p { font-size: 15px; color: var(--text-secondary); line-height: 1.8; }

.comment-form { margin-bottom: 24px; }
.comment-input :deep(.el-textarea__inner) { border-radius: 14px !important; }
.btn-comment {
  margin-top: 12px; padding: 10px 24px;
  background: var(--gradient-pink-purple); color: #fff;
  border: none; border-radius: 12px;
  font-size: 14px; font-weight: 600; cursor: pointer;
  transition: all 0.3s ease;
}
.btn-comment:hover { transform: translateY(-2px); box-shadow: var(--shadow-pink); }

.comment-item { padding: 16px 0; border-bottom: 1px solid var(--border-color); }
.comment-item:last-child { border-bottom: none; }
.comment-header { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
.comment-user { font-size: 14px; font-weight: 600; color: var(--text-primary); }
.comment-time { font-size: 12px; color: var(--text-muted); margin-left: auto; }
.comment-content { font-size: 14px; color: var(--text-secondary); line-height: 1.6; padding-left: 46px; }

.empty-comments { text-align: center; padding: 40px 0; color: var(--text-muted); }
.empty-icon { font-size: 40px; display: block; margin-bottom: 8px; }

@media (max-width: 768px) {
  .detail-main { flex-direction: column; padding: 20px; }
  .detail-left { width: 100%; max-width: 260px; margin: 0 auto; }
  .action-buttons { flex-wrap: wrap; }
}
</style>
