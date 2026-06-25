<template>
  <div class="wanted-page">
    <div class="page-header">
      <h2 class="page-title">📢 求购广场</h2>
      <button class="btn-publish" @click="showDialog = true">发布求购</button>
    </div>

    <div class="wanted-grid" v-loading="loading">
      <div v-for="post in posts" :key="post.id" class="wanted-card hover-lift">
        <div class="wanted-header">
          <span class="wanted-icon">🔍</span>
          <span class="wanted-book">{{ post.bookName }}</span>
          <span class="wanted-price" v-if="post.maxPrice">预算 ¥{{ post.maxPrice }}</span>
        </div>
        <div class="wanted-meta">
          <span v-if="post.author">✍️ {{ post.author }}</span>
          <span v-if="post.publisher">🏢 {{ post.publisher }}</span>
        </div>
        <p class="wanted-desc" v-if="post.description">{{ post.description }}</p>
        <div class="wanted-footer">
          <span class="wanted-time">{{ formatTime(post.createTime) }}</span>
          <button class="btn-contact" @click="handleContact(post)">💬 我有这本书</button>
        </div>
      </div>
      <div v-if="!loading && posts.length === 0" class="empty-state">
        <span class="empty-icon">📭</span>
        <p>还没有求购信息</p>
      </div>
    </div>

    <el-dialog v-model="showDialog" title="发布求购" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="书名" required>
          <el-input v-model="form.bookName" placeholder="请输入想要的书名" />
        </el-form-item>
        <el-form-item label="作者">
          <el-input v-model="form.author" placeholder="可选" />
        </el-form-item>
        <el-form-item label="出版社">
          <el-input v-model="form.publisher" placeholder="可选" />
        </el-form-item>
        <el-form-item label="预算">
          <el-input-number v-model="form.maxPrice" :min="0" :precision="2" placeholder="最高接受价格" style="width:100%" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="补充说明..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handlePublish" :loading="publishing">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getWantedList, createWanted } from '@/api'

const router = useRouter()
const loading = ref(false)
const publishing = ref(false)
const showDialog = ref(false)
const posts = ref([])

const form = reactive({
  bookName: '', author: '', publisher: '', maxPrice: null, description: ''
})

function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleString('zh-CN')
}

async function fetchPosts() {
  loading.value = true
  try {
    const res = await getWantedList({ page: 1, size: 20 })
    posts.value = res.data.records || []
  } catch (e) {
    ElMessage.error('获取求购列表失败')
  } finally {
    loading.value = false
  }
}

async function handlePublish() {
  if (!form.bookName.trim()) { ElMessage.warning('请输入书名'); return }
  publishing.value = true
  try {
    await createWanted({ ...form, bookName: form.bookName.trim() })
    ElMessage.success('发布成功')
    showDialog.value = false
    Object.assign(form, { bookName: '', author: '', publisher: '', maxPrice: null, description: '' })
    fetchPosts()
  } catch (e) {
    ElMessage.error(e.message || '发布失败')
  } finally {
    publishing.value = false
  }
}

function handleContact(post) {
  router.push({ path: '/user/messages', query: { userId: post.userId, username: '求购者' } })
}

onMounted(fetchPosts)
</script>

<style scoped>
.wanted-page { max-width: 900px; margin: 0 auto; }

.page-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px; font-weight: 800;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.btn-publish {
  padding: 10px 24px;
  background: var(--gradient-yellow-orange);
  color: #fff; border: none;
  border-radius: 24px;
  font-size: 14px; font-weight: 700;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(251, 191, 36, 0.3);
}
.btn-publish:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(251, 191, 36, 0.4); }

.wanted-grid { display: flex; flex-direction: column; gap: 14px; }

.wanted-card {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  border-radius: var(--radius-md);
  padding: 20px 24px;
  border: 2px solid var(--border-color);
  transition: all 0.3s ease;
}
.wanted-card:hover { border-color: var(--purple-light); }

.wanted-header { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
.wanted-icon { font-size: 20px; }
.wanted-book { font-size: 16px; font-weight: 700; color: var(--text-primary); }
.wanted-price { margin-left: auto; font-size: 14px; font-weight: 700; color: var(--orange); }

.wanted-meta { display: flex; gap: 16px; font-size: 13px; color: var(--text-muted); margin-bottom: 8px; }
.wanted-desc { font-size: 14px; color: var(--text-secondary); line-height: 1.6; margin-bottom: 10px; }

.wanted-footer { display: flex; justify-content: space-between; align-items: center; }
.wanted-time { font-size: 12px; color: var(--text-muted); }

.btn-contact {
  padding: 6px 16px;
  background: var(--cyan-bg); color: var(--cyan);
  border: 1px solid var(--cyan-light);
  border-radius: 20px;
  font-size: 13px; font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}
.btn-contact:hover { background: var(--cyan); color: #fff; }

.empty-state { text-align: center; padding: 60px 0; color: var(--text-muted); }
.empty-icon { font-size: 48px; display: block; margin-bottom: 12px; }
</style>
