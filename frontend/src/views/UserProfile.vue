<template>
  <div class="profile-page">
    <div class="profile-card">
      <h2 class="profile-title">个人中心</h2>
      <div class="profile-header">
        <div class="avatar-section">
          <el-avatar :size="80" :src="userInfo.avatar" />
          <el-upload
            class="avatar-upload"
            :show-file-list="false"
            :before-upload="beforeAvatarUpload"
            :http-request="handleAvatarUpload"
            accept="image/*"
          >
            <el-button type="primary" size="small" circle>+</el-button>
          </el-upload>
        </div>
        <div class="profile-info">
          <h3>{{ userInfo.nickname || userInfo.username }}</h3>
          <p>用户名：{{ userInfo.username }}</p>
          <p>手机号：{{ userInfo.phone || '未绑定' }}</p>
          <p>信用分：{{ userInfo.creditScore || 100 }}</p>
          <p>注册时间：{{ userInfo.createTime }}</p>
        </div>
      </div>
      <el-tabs v-model="activeTab" class="profile-tabs">
        <el-tab-pane label="修改资料" name="info">
          <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="80px" style="max-width: 500px">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="infoForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="infoLoading" @click="handleUpdateInfo">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="修改密码" name="password">
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 500px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" show-password />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请确认新密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="pwdLoading" @click="handleUpdatePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import { updateUserInfo, updatePassword, uploadAvatar } from '@/api'

const store = useStore()
const activeTab = ref('info')
const infoFormRef = ref(null)
const pwdFormRef = ref(null)
const infoLoading = ref(false)
const pwdLoading = ref(false)

const userInfo = computed(() => store.state.userInfo)

const infoForm = reactive({
  nickname: '',
  phone: ''
})

const infoRules = {
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }]
}

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

function beforeAvatarUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

async function handleAvatarUpload(options) {
  try {
    const res = await uploadAvatar(options.file)
    await store.dispatch('getUserInfo')
    ElMessage.success('头像上传成功')
  } catch (error) {
    ElMessage.error(error.message || '上传失败')
  }
}

async function handleUpdateInfo() {
  const valid = await infoFormRef.value.validate().catch(() => false)
  if (!valid) return

  infoLoading.value = true
  try {
    await updateUserInfo({
      phone: infoForm.phone,
      avatar: userInfo.value.avatar
    })
    await store.dispatch('getUserInfo')
    ElMessage.success('修改成功')
  } catch (error) {
    ElMessage.error(error.message || '修改失败')
  } finally {
    infoLoading.value = false
  }
}

async function handleUpdatePassword() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return

  pwdLoading.value = true
  try {
    await updatePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    store.dispatch('logout')
  } catch (error) {
    ElMessage.error(error.message || '修改失败')
  } finally {
    pwdLoading.value = false
  }
}

onMounted(() => {
  infoForm.nickname = userInfo.value.nickname || ''
  infoForm.phone = userInfo.value.phone || ''
})
</script>

<style scoped>
.profile-page { max-width: 800px; margin: 0 auto; }

.profile-card {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  border-radius: var(--radius-xl);
  padding: 36px;
  border: 2px solid var(--border-color);
  box-shadow: var(--shadow-md);
}

.profile-title {
  font-size: 24px; font-weight: 800;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px dashed var(--border-color);
}

.profile-header {
  display: flex; align-items: center; gap: 24px;
  margin-bottom: 28px; padding: 24px;
  background: linear-gradient(135deg, var(--purple-bg), var(--pink-bg));
  border-radius: var(--radius-md);
}

.avatar-section { position: relative; }
.avatar-section :deep(.el-avatar) { border: 3px solid var(--purple-light); box-shadow: var(--shadow-pink); }

.avatar-upload {
  position: absolute; bottom: -4px; right: -4px;
}
.avatar-upload :deep(.el-button) {
  width: 30px; height: 30px; font-size: 16px;
  background: var(--gradient-pink-purple) !important;
  border: 2px solid #fff !important;
}

.profile-info h3 {
  font-size: 20px; font-weight: 700;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 8px;
}
.profile-info p { font-size: 14px; color: var(--text-secondary); margin-bottom: 4px; }

.profile-tabs { margin-top: 8px; }
.profile-tabs :deep(.el-tabs__item) { font-weight: 600 !important; }
.profile-tabs :deep(.el-tabs__active-bar) { background: var(--gradient-pink-purple) !important; }
.profile-tabs :deep(.el-tabs__item.is-active) { color: var(--purple) !important; }
</style>
