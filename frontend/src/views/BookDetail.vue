<template>
  <div class="book-detail-page" v-loading="loading">
    <div class="detail-main" v-if="book">
      <div class="detail-left">
        <div class="cover-large">
          <img :src="getBookCoverUrl(book)" :alt="book.bookName" />
        </div>
      </div>
      <div class="detail-right">
        <h1 class="book-name">{{ book.bookName }}</h1>
        <div class="book-meta">
          <div class="meta-item">
            <span class="meta-label">作者：</span>
            <span>{{ book.author }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-label">出版社：</span>
            <span>{{ book.publisher || '未知' }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-label">ISBN：</span>
            <span>{{ book.isbn || '未知' }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-label">分类：</span>
            <span>{{ book.categoryName || '未分类' }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-label">成色：</span>
            <el-tag :type="getQualityType(book.quality)" size="small">{{ getQualityLabel(book.quality) }}</el-tag>
          </div>
        </div>
        <div class="price-section">
          <span class="price-now">&yen;{{ book.sellPrice }}</span>
          <span class="price-ori" v-if="book.originalPrice">&yen;{{ book.originalPrice }}</span>
        </div>
        <div class="seller-info">
          <el-avatar :size="40" :src="book.sellerAvatar" />
          <div class="seller-detail">
            <p class="seller-name">{{ book.sellerName }}</p>
            <p class="seller-time">发布于 {{ book.createTime }}</p>
          </div>
        </div>
        <div class="action-buttons">
          <el-button type="danger" size="large" @click="handleBuy" :disabled="isOwner">
            <el-icon><ShoppingCart /></el-icon>
            立即购买
          </el-button>
          <el-button :type="isCollected ? 'warning' : 'default'" size="large" @click="handleCollect" :disabled="isOwner">
            <el-icon><Star /></el-icon>
            {{ isCollected ? '已收藏' : '收藏' }}
          </el-button>
          <el-button size="large" @click="handleContact" :disabled="isOwner">
            <el-icon><ChatDotRound /></el-icon>
            联系卖家
          </el-button>
        </div>
      </div>
    </div>
    <div class="detail-description" v-if="book">
      <h3>图书描述</h3>
      <p>{{ book.description || '暂无描述' }}</p>
    </div>
    <div class="comment-section" v-if="book">
      <h3>评论区</h3>
      <div class="comment-form" v-if="isLoggedIn && !isOwner">
        <el-input
          v-model="commentContent"
          type="textarea"
          :rows="3"
          placeholder="写下你的评论..."
          maxlength="500"
          show-word-limit
        />
        <el-button type="primary" class="comment-submit" @click="handleAddComment" :loading="commentLoading">
          发表评论
        </el-button>
      </div>
      <div class="comment-list" v-if="comments.length > 0">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-header">
            <el-avatar :size="32" :src="comment.userAvatar" />
            <span class="comment-user">{{ comment.username }}</span>
            <span class="comment-time">{{ comment.createTime }}</span>
          </div>
          <p class="comment-content">{{ comment.content }}</p>
        </div>
      </div>
      <el-empty v-else description="暂无评论" :image-size="80" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ShoppingCart, Star, ChatDotRound } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getBookDetail, getBookComments, addComment,
  addCollect, removeCollect, checkCollect, createOrder
} from '@/api'
import { proxyImageUrl, getBookCoverUrl } from '@/utils/image'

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

const defaultCover = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjI2MCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMjAwIiBoZWlnaHQ9IjI2MCIgZmlsbD0iI2YwZjJmNSIvPjx0ZXh0IHg9IjEwMCIgeT0iMTMwIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjYzBjNGNjIiBmb250LXNpemU9IjE2Ij7mmoLml6DlsIHpnaI8L3RleHQ+PC9zdmc+'

function getQualityType(quality) {
  const map = { 1: 'success', 2: '', 3: 'warning', 4: 'warning', 5: 'danger' }
  return map[quality] || 'info'
}

function getQualityLabel(quality) {
  const map = { 1: '全新', 2: '几乎全新', 3: '良好', 4: '一般', 5: '较差' }
  return map[quality] || '未知'
}

async function fetchBookDetail() {
  loading.value = true
  try {
    const res = await getBookDetail(route.params.id)
    book.value = res.data
    if (isLoggedIn.value && !isOwner.value) {
      checkCollectStatus()
    }
  } catch (error) {
    ElMessage.error('获取图书详情失败')
  } finally {
    loading.value = false
  }
}

async function fetchComments() {
  try {
    const res = await getBookComments(route.params.id)
    comments.value = res.data || []
  } catch (error) {
    console.error('获取评论失败', error)
  }
}

async function checkCollectStatus() {
  try {
    const res = await checkCollect(route.params.id)
    isCollected.value = res.data
  } catch (error) {
    console.error('检查收藏状态失败', error)
  }
}

async function handleBuy() {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  try {
    await ElMessageBox.confirm(`确认购买《${book.value.bookName}》？`, '确认购买', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'info'
    })
    await createOrder({ bookId: book.value.id })
    ElMessage.success('下单成功')
    router.push('/user/orders')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '下单失败')
    }
  }
}

async function handleCollect() {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  try {
    if (isCollected.value) {
      await removeCollect(book.value.id)
      isCollected.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addCollect(book.value.id)
      isCollected.value = true
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

function handleContact() {
  if (!isLoggedIn.value) {
    router.push('/login')
    return
  }
  router.push({
    path: '/user/messages',
    query: { userId: book.value.userId, username: book.value.sellerName }
  })
}

async function handleAddComment() {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  commentLoading.value = true
  try {
    await addComment({
      bookId: book.value.id,
      content: commentContent.value.trim()
    })
    ElMessage.success('评论成功')
    commentContent.value = ''
    fetchComments()
  } catch (error) {
    ElMessage.error(error.message || '评论失败')
  } finally {
    commentLoading.value = false
  }
}

onMounted(() => {
  fetchBookDetail()
  fetchComments()
})
</script>

<style scoped>
.book-detail-page {
  max-width: 1000px;
  margin: 0 auto;
}

.detail-main {
  display: flex;
  gap: 32px;
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.detail-left {
  width: 320px;
  flex-shrink: 0;
}

.cover-large {
  width: 100%;
  padding-top: 130%;
  position: relative;
  border-radius: 8px;
  overflow: hidden;
  background: #f0f2f5;
}

.cover-large img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-right {
  flex: 1;
}

.book-name {
  font-size: 24px;
  font-weight: 700;
  color: #333;
  margin-bottom: 20px;
}

.book-meta {
  margin-bottom: 20px;
}

.meta-item {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.meta-label {
  color: #999;
}

.price-section {
  padding: 16px 0;
  border-top: 1px solid #ebeef5;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 20px;
}

.price-now {
  font-size: 32px;
  font-weight: 700;
  color: #f56c6c;
}

.price-ori {
  font-size: 16px;
  color: #c0c4cc;
  text-decoration: line-through;
  margin-left: 12px;
}

.seller-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
}

.seller-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.seller-time {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.detail-description {
  background: #fff;
  border-radius: 12px;
  padding: 24px 32px;
  margin-top: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.detail-description h3 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #333;
}

.detail-description p {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
}

.comment-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px 32px;
  margin-top: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.comment-section h3 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #333;
}

.comment-form {
  margin-bottom: 24px;
}

.comment-submit {
  margin-top: 12px;
}

.comment-item {
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.comment-user {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.comment-time {
  font-size: 12px;
  color: #c0c4cc;
  margin-left: auto;
}

.comment-content {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  padding-left: 40px;
}

@media (max-width: 768px) {
  .detail-main {
    flex-direction: column;
    padding: 20px;
  }
  .detail-left {
    width: 100%;
    max-width: 280px;
    margin: 0 auto;
  }
  .action-buttons {
    flex-wrap: wrap;
  }
}
</style>
