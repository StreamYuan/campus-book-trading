<template>
  <el-dialog v-model="visible" title="选择支付方式" width="420px" :close-on-click-modal="false" @close="handleClose">
    <div class="payment-amount">
      <span class="label">支付金额</span>
      <span class="amount">&yen;{{ amount }}</span>
    </div>

    <div class="payment-methods">
      <div
        class="method-card"
        :class="{ active: selectedMethod === 'wechat' }"
        @click="selectedMethod = 'wechat'"
      >
        <div class="method-icon wechat-icon">💚</div>
        <div class="method-info">
          <span class="method-name">微信支付</span>
          <span class="method-desc">推荐安装微信的用户使用</span>
        </div>
        <el-icon v-if="selectedMethod === 'wechat'" class="check-icon" color="#07c160"><CircleCheckFilled /></el-icon>
      </div>

      <div
        class="method-card"
        :class="{ active: selectedMethod === 'alipay' }"
        @click="selectedMethod = 'alipay'"
      >
        <div class="method-icon alipay-icon">💙</div>
        <div class="method-info">
          <span class="method-name">支付宝</span>
          <span class="method-desc">推荐安装支付宝的用户使用</span>
        </div>
        <el-icon v-if="selectedMethod === 'alipay'" class="check-icon" color="#1677ff"><CircleCheckFilled /></el-icon>
      </div>
    </div>

    <div v-if="showQR" class="qr-section">
      <div class="qr-container">
        <div class="qr-code-placeholder">
          <div class="qr-icon">{{ selectedMethod === 'wechat' ? '💚' : '💙' }}</div>
          <div class="qr-text">{{ selectedMethod === 'wechat' ? '微信扫码支付' : '支付宝扫码支付' }}</div>
          <div class="qr-amount">&yen;{{ amount }}</div>
          <div class="qr-tip">请使用{{ selectedMethod === 'wechat' ? '微信' : '支付宝' }}扫一扫完成支付</div>
          <div class="qr-loading">
            <el-icon class="is-loading" :size="24"><Loading /></el-icon>
            <span>等待支付中...</span>
          </div>
        </div>
      </div>
      <div class="qr-actions">
        <el-button @click="simulatePay" type="primary" size="large" :loading="paying" style="width: 100%">
          💰 模拟支付成功
        </el-button>
      </div>
    </div>

    <template #footer v-if="!showQR">
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="confirmPay" :loading="creating">
        确认支付 &yen;{{ amount }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { CircleCheckFilled, Loading } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: Boolean,
  orderId: [Number, String],
  amount: [Number, String]
})

const emit = defineEmits(['update:modelValue', 'success'])

const visible = ref(false)
const selectedMethod = ref('wechat')
const showQR = ref(false)
const creating = ref(false)
const paying = ref(false)

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val) {
    selectedMethod.value = 'wechat'
    showQR.value = false
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

function confirmPay() {
  showQR.value = true
}

function simulatePay() {
  paying.value = true
  setTimeout(() => {
    paying.value = false
    visible.value = false
    emit('success', { method: selectedMethod.value, orderId: props.orderId })
  }, 1500)
}

function handleClose() {
  showQR.value = false
}
</script>

<style scoped>
.payment-amount {
  text-align: center;
  padding: 20px 0;
  border-bottom: 1px dashed #eee;
  margin-bottom: 20px;
}

.payment-amount .label {
  font-size: 14px;
  color: #999;
  display: block;
  margin-bottom: 8px;
}

.payment-amount .amount {
  font-size: 36px;
  font-weight: 800;
  background: linear-gradient(135deg, #667eea, #764ba2);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.payment-methods {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
}

.method-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  border: 2px solid #eee;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.method-card:hover {
  border-color: #c0c4fc;
  background: #f8f8ff;
}

.method-card.active {
  border-color: #667eea;
  background: #f0f0ff;
}

.method-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.wechat-icon { background: #e8f8e8; }
.alipay-icon { background: #e8f0ff; }

.method-info {
  flex: 1;
}

.method-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  display: block;
}

.method-desc {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.check-icon {
  font-size: 22px;
}

.qr-section {
  text-align: center;
}

.qr-container {
  padding: 20px 0;
}

.qr-code-placeholder {
  display: inline-block;
  padding: 30px 40px;
  border: 2px dashed #ddd;
  border-radius: 16px;
  background: #fafafa;
}

.qr-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.qr-text {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.qr-amount {
  font-size: 28px;
  font-weight: 800;
  color: #f56c6c;
  margin-bottom: 8px;
}

.qr-tip {
  font-size: 13px;
  color: #999;
  margin-bottom: 16px;
}

.qr-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #667eea;
  font-size: 14px;
}

.qr-actions {
  margin-top: 16px;
}
</style>
