<template>
  <div class="messages-page">
    <div class="messages-card">
      <div class="messages-header">
        <h2>消息中心</h2>
        <el-radio-group v-model="activeTab" size="small">
          <el-radio-button value="chat">私信</el-radio-button>
          <el-radio-button value="notifications">系统通知</el-radio-button>
        </el-radio-group>
      </div>

      <div class="messages-body" v-if="activeTab === 'chat'">
        <div class="conversation-panel">
          <div class="panel-header">
            <span>会话列表</span>
            <el-button type="primary" size="small" @click="showNewChatDialog">
              <el-icon><Edit /></el-icon>
              新私信
            </el-button>
          </div>
          <div class="conversation-list" v-loading="convLoading">
            <div
              v-for="conv in conversations"
              :key="conv.partnerId"
              class="conversation-item"
              :class="{ active: activePartnerId === conv.partnerId }"
              @click="openChat(conv)"
            >
              <el-avatar :size="40" :src="conv.partnerAvatar" />
              <div class="conv-info">
                <div class="conv-top">
                  <span class="conv-name">{{ conv.partnerUsername }}</span>
                  <span class="conv-time">{{ formatTime(conv.lastTime) }}</span>
                </div>
                <div class="conv-bottom">
                  <span class="conv-last">{{ conv.lastContent }}</span>
                  <el-badge v-if="conv.unreadCount > 0" :value="conv.unreadCount" class="conv-badge" />
                </div>
              </div>
            </div>
            <el-empty v-if="!convLoading && conversations.length === 0" description="暂无会话" />
          </div>
        </div>

        <div class="chat-panel" v-if="activePartnerId">
          <div class="chat-header">
            <el-avatar :size="32" :src="activePartner?.partnerAvatar" />
            <span class="chat-partner-name">{{ activePartner?.partnerUsername }}</span>
          </div>
          <div class="chat-messages" ref="chatMessagesRef" v-loading="chatLoading">
            <div
              v-for="msg in chatMessages"
              :key="msg.id"
              class="message-item"
              :class="{ 'message-self': msg.fromUserId === currentUserId }"
            >
              <el-avatar :size="32" :src="msg.fromAvatar" v-if="msg.fromUserId !== currentUserId" />
              <div class="message-bubble" :class="{ 'bubble-self': msg.fromUserId === currentUserId }">
                {{ msg.content }}
              </div>
              <el-avatar :size="32" :src="msg.fromAvatar" v-if="msg.fromUserId === currentUserId" />
            </div>
            <el-empty v-if="!chatLoading && chatMessages.length === 0" description="暂无消息，发送第一条消息吧" />
          </div>
          <div class="chat-input-area">
            <div class="quick-replies" v-if="activePartnerId">
              <span class="quick-reply-label">快捷提问：</span>
              <span
                v-for="(q, idx) in quickReplies"
                :key="idx"
                class="quick-reply-chip"
                @click="sendQuickReply(q)"
              >{{ q }}</span>
            </div>
            <div class="chat-input-row">
              <el-input
                v-model="chatInput"
                placeholder="输入消息..."
                @keyup.enter="handleSend"
                :disabled="sendLoading"
                class="chat-text-input"
              />
              <button class="send-btn" @click="handleSend" :disabled="sendLoading || !chatInput.trim()">
                <span v-if="!sendLoading">发送</span>
                <span v-else>...</span>
              </button>
            </div>
          </div>
        </div>
        <div class="chat-panel chat-placeholder" v-else>
          <el-empty description="选择一个会话开始聊天" />
        </div>
      </div>

      <div class="notifications-panel" v-if="activeTab === 'notifications'" v-loading="notifLoading">
        <div
          v-for="notif in notifications"
          :key="notif.id"
          class="notification-item"
          :class="{ unread: notif.isRead === 0 }"
          @click="handleNotifClick(notif)"
        >
          <div class="notif-icon">
            <el-icon :size="20"><Bell /></el-icon>
          </div>
          <div class="notif-content">
            <div class="notif-title">
              {{ notif.title }}
              <el-tag v-if="notif.isRead === 0" size="small" type="warning">未读</el-tag>
            </div>
            <div class="notif-text">{{ notif.content }}</div>
            <div class="notif-time">{{ formatTime(notif.createTime) }}</div>
          </div>
        </div>
        <el-empty v-if="!notifLoading && notifications.length === 0" description="暂无系统通知" />
      </div>
    </div>

    <el-dialog v-model="newChatVisible" title="发送私信" width="450px">
      <el-form :model="newChatForm" label-width="80px">
        <el-form-item label="接收用户">
          <el-input v-model="newChatForm.username" placeholder="请输入对方用户名" />
        </el-form-item>
        <el-form-item label="消息内容">
          <el-input
            v-model="newChatForm.content"
            type="textarea"
            :rows="3"
            placeholder="请输入消息内容..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="newChatVisible = false">取消</el-button>
        <el-button type="primary" :loading="sendLoading" @click="handleNewChatSend">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useStore } from 'vuex'
import { Edit, Bell } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getConversations, getChatMessages, getNotifications, sendMessage, readMessage } from '@/api'

const router = useRouter()
const route = useRoute()
const store = useStore()

const activeTab = ref('chat')
const conversations = ref([])
const chatMessages = ref([])
const notifications = ref([])
const activePartnerId = ref(null)
const activePartner = ref(null)
const chatInput = ref('')
const chatMessagesRef = ref(null)
const convLoading = ref(false)
const chatLoading = ref(false)
const notifLoading = ref(false)
const sendLoading = ref(false)
const newChatVisible = ref(false)
const newChatForm = ref({ username: '', content: '' })

const currentUserId = computed(() => store.getters.userId)

const quickReplies = [
  '你好，这本书还有吗？',
  '可以便宜一点吗？',
  '书有几成新？有笔记吗？',
  '在哪里交易？可以校内面交吗？',
  '什么时候方便交易？'
]

let pollTimer = null

function showNewChatDialog() {
  newChatVisible.value = true
}

async function fetchConversations() {
  convLoading.value = true
  try {
    const res = await getConversations()
    conversations.value = res.data || []
  } catch (e) {
    console.error('获取会话列表失败', e)
  } finally {
    convLoading.value = false
  }
}

async function fetchNotifications() {
  notifLoading.value = true
  try {
    const res = await getNotifications()
    notifications.value = res.data || []
  } catch (e) {
    console.error('获取通知失败', e)
  } finally {
    notifLoading.value = false
  }
}

async function fetchChatMessages() {
  if (!activePartnerId.value) return
  chatLoading.value = true
  try {
    const res = await getChatMessages(activePartnerId.value)
    chatMessages.value = res.data || []
    await nextTick()
    scrollToBottom()
  } catch (e) {
    console.error('获取聊天记录失败', e)
  } finally {
    chatLoading.value = false
  }
}

function openChat(conv) {
  activePartnerId.value = conv.partnerId
  activePartner.value = conv
  fetchChatMessages()
}

async function handleSend() {
  const content = chatInput.value.trim()
  if (!content || !activePartnerId.value) return
  sendLoading.value = true
  try {
    await sendMessage({ toUserId: activePartnerId.value, content })
    chatInput.value = ''
    await fetchChatMessages()
    await fetchConversations()
  } catch (e) {
    ElMessage.error(e.message || '发送失败')
  } finally {
    sendLoading.value = false
  }
}

function sendQuickReply(text) {
  chatInput.value = text
  handleSend()
}

async function handleNewChatSend() {
  const username = newChatForm.value.username.trim()
  const content = newChatForm.value.content.trim()
  if (!username || !content) {
    ElMessage.warning('请填写完整信息')
    return
  }
  sendLoading.value = true
  try {
    const res = await sendMessage({ toUserId: null, toUsername: username, content })
    ElMessage.success('发送成功')
    newChatVisible.value = false
    newChatForm.value = { username: '', content: '' }
    await fetchConversations()
  } catch (e) {
    ElMessage.error(e.message || '发送失败')
  } finally {
    sendLoading.value = false
  }
}

async function handleNotifClick(notif) {
  if (notif.isRead === 0) {
    try {
      await readMessage(notif.id)
      notif.isRead = 1
    } catch (e) {
      console.error('标记已读失败', e)
    }
  }
  if (notif.relatedId) {
    router.push(`/user/orders`)
  }
}

function scrollToBottom() {
  if (chatMessagesRef.value) {
    chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
  }
}

function formatTime(time) {
  if (!time) return ''
  const d = new Date(time)
  const now = new Date()
  const diff = now - d
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return month + '-' + day + ' ' + String(d.getHours()).padStart(2, '0') + ':' + String(d.getMinutes()).padStart(2, '0')
}

function startPolling() {
  stopPolling()
  pollTimer = setInterval(() => {
    fetchConversations()
    if (activePartnerId.value) {
      fetchChatMessages()
    }
  }, 5000)
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

watch(activeTab, (val) => {
  if (val === 'notifications') {
    fetchNotifications()
  }
})

onMounted(async () => {
  await fetchConversations()
  startPolling()

  const targetUserId = route.query.userId
  const targetUsername = route.query.username
  if (targetUserId && targetUsername) {
    const existing = conversations.value.find(c => c.partnerId === Number(targetUserId))
    if (existing) {
      openChat(existing)
    } else {
      activePartnerId.value = Number(targetUserId)
      activePartner.value = {
        partnerId: Number(targetUserId),
        partnerUsername: targetUsername,
        partnerAvatar: null,
        lastContent: '',
        lastTime: null,
        unreadCount: 0
      }
      await fetchChatMessages()
    }
  }
})

onUnmounted(() => {
  stopPolling()
})
</script>

<style scoped>
.messages-page {
  max-width: 1100px;
  margin: 0 auto;
}

.messages-card {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  border-radius: var(--radius-xl);
  border: 2px solid var(--border-color);
  box-shadow: var(--shadow-md);
  overflow: hidden;
  height: calc(100vh - 160px);
  display: flex;
  flex-direction: column;
}

.messages-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #ebeef5;
}

.messages-header h2 {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.messages-body {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.conversation-panel {
  width: 300px;
  border-right: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #ebeef5;
  font-size: 14px;
  font-weight: 500;
  color: #666;
}

.conversation-list {
  flex: 1;
  overflow-y: auto;
}

.conversation-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  cursor: pointer;
  transition: background 0.2s;
  border-bottom: 1px solid #f5f5f5;
}

.conversation-item:hover {
  background: #f5f7fa;
}

.conversation-item.active {
  background: #ecf5ff;
}

.conv-info {
  flex: 1;
  min-width: 0;
}

.conv-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.conv-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.conv-time {
  font-size: 11px;
  color: #999;
}

.conv-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.conv-last {
  font-size: 12px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 180px;
}

.conv-badge {
  flex-shrink: 0;
}

.chat-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.chat-placeholder {
  justify-content: center;
  align-items: center;
}

.chat-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 20px;
  border-bottom: 1px solid #ebeef5;
  background: #fafafa;
}

.chat-partner-name {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px 20px;
  background: #f5f7fa;
}

.message-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 16px;
}

.message-self {
  flex-direction: row-reverse;
}

.message-bubble {
  max-width: 60%;
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
  background: #fff;
  color: #333;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.06);
}

.bubble-self {
  background: #409eff;
  color: #fff;
}

.chat-input-area {
  padding: 12px 20px;
  border-top: 1px solid var(--border-color);
}

.quick-replies {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
  margin-bottom: 10px;
}

.quick-reply-label {
  font-size: 12px;
  color: var(--text-muted);
  font-weight: 600;
  white-space: nowrap;
}

.quick-reply-chip {
  display: inline-block;
  padding: 4px 12px;
  background: var(--purple-bg);
  color: var(--purple);
  border-radius: 16px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 1px solid transparent;
}

.quick-reply-chip:hover {
  background: var(--gradient-pink-purple);
  color: #fff;
  transform: translateY(-1px);
  box-shadow: var(--shadow-pink);
}

.chat-input-row {
  display: flex;
  gap: 10px;
  align-items: center;
}

.chat-text-input {
  flex: 1;
}

.send-btn {
  padding: 10px 24px;
  background: var(--gradient-pink-purple);
  color: #fff;
  border: none;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: var(--shadow-pink);
  white-space: nowrap;
}

.send-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 107, 157, 0.35);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.notifications-panel {
  flex: 1;
  overflow-y: auto;
  padding: 0;
}

.notification-item {
  display: flex;
  gap: 14px;
  padding: 16px 20px;
  border-bottom: 1px solid #f5f5f5;
  cursor: pointer;
  transition: background 0.2s;
}

.notification-item:hover {
  background: #f5f7fa;
}

.notification-item.unread {
  background: #f0f7ff;
}

.notif-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #ecf5ff;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #409eff;
  flex-shrink: 0;
}

.notif-content {
  flex: 1;
  min-width: 0;
}

.notif-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 6px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.notif-text {
  font-size: 13px;
  color: #666;
  margin-bottom: 6px;
  line-height: 1.5;
}

.notif-time {
  font-size: 12px;
  color: #999;
}
</style>
