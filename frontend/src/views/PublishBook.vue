<template>
  <div class="publish-page">
    <div class="publish-card">
      <h2 class="publish-title">发布图书</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="large">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="书名" prop="bookName">
              <el-input v-model="form.bookName" placeholder="请输入书名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="作者" prop="author">
              <el-input v-model="form.author" placeholder="请输入作者" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="ISBN" prop="isbn">
              <el-input v-model="form.isbn" placeholder="请输入ISBN号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出版社" prop="publisher">
              <el-input v-model="form.publisher" placeholder="请输入出版社" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
                <el-option
                  v-for="cat in categories"
                  :key="cat.id"
                  :label="cat.name"
                  :value="cat.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="成色" prop="quality">
              <el-select v-model="form.quality" placeholder="请选择成色" style="width: 100%">
                <el-option label="全新" :value="1" />
                <el-option label="几乎全新" :value="2" />
                <el-option label="良好" :value="3" />
                <el-option label="一般" :value="4" />
                <el-option label="较差" :value="5" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="原价" prop="originalPrice">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" placeholder="请输入原价" style="width: 100%" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="售价" prop="sellPrice">
              <el-input-number v-model="form.sellPrice" :min="0" :precision="2" placeholder="请输入售价" style="width: 100%" controls-position="right" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="封面图片">
          <el-upload
            class="cover-upload"
            :show-file-list="false"
            :before-upload="beforeCoverUpload"
            :http-request="handleCoverUpload"
            accept="image/*"
          >
            <img v-if="form.coverImg" :src="form.coverImg" class="cover-preview" />
            <el-icon v-else class="cover-upload-icon"><Plus /></el-icon>
            <div v-if="!form.coverImg" class="cover-upload-text">点击上传实拍图</div>
          </el-upload>
          <p class="upload-tip">支持 JPG/PNG，大小不超过 5MB</p>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请描述图书的使用情况..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">发布图书</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { publishBook, getCategoryList, uploadBookCover } from '@/api'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const categories = ref([])

const form = reactive({
  bookName: '',
  author: '',
  isbn: '',
  publisher: '',
  categoryId: null,
  quality: null,
  originalPrice: null,
  sellPrice: null,
  coverImg: '',
  description: ''
})

const rules = {
  bookName: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  quality: [{ required: true, message: '请选择成色', trigger: 'change' }],
  sellPrice: [{ required: true, message: '请输入售价', trigger: 'blur' }]
}

async function fetchCategories() {
  try {
    const res = await getCategoryList()
    categories.value = res.data || []
  } catch (error) {
    console.error('获取分类失败', error)
  }
}

function beforeCoverUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

async function handleCoverUpload(options) {
  try {
    const res = await uploadBookCover(options.file)
    form.coverImg = res.data
    ElMessage.success('封面上传成功')
  } catch (error) {
    ElMessage.error('封面上传失败')
  }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await publishBook(form)
    ElMessage.success('发布成功，等待审核')
    router.push('/user/books')
  } catch (error) {
    ElMessage.error(error.message || '发布失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchCategories()
})
</script>

<style scoped>
.publish-page { max-width: 800px; margin: 0 auto; }

.publish-card {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  border-radius: var(--radius-xl);
  padding: 36px;
  border: 2px solid var(--border-color);
  box-shadow: var(--shadow-md);
}

.publish-title {
  font-size: 24px; font-weight: 800;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 28px;
  padding-bottom: 16px;
  border-bottom: 2px dashed var(--border-color);
}

.cover-upload {
  border: 3px dashed var(--purple-light) !important;
  border-radius: var(--radius-md) !important;
  cursor: pointer;
  width: 200px; height: 260px;
  display: flex; flex-direction: column;
  align-items: center; justify-content: center;
  transition: all 0.3s ease;
  overflow: hidden;
  background: var(--purple-bg);
}
.cover-upload:hover { border-color: var(--purple) !important; background: #fff; box-shadow: var(--shadow-pink); }

.cover-preview { width: 100%; height: 100%; object-fit: cover; }
.cover-upload-icon { font-size: 36px; color: var(--purple-light); margin-bottom: 8px; }
.cover-upload-text { font-size: 13px; color: var(--text-muted); font-weight: 600; }
.upload-tip { font-size: 12px; color: var(--text-muted); margin-top: 6px; }
</style>
