<template>
  <div class="payment-page">
    <div class="payment-container">
      <!-- Payment Header -->
      <div class="payment-header">
        <div class="back-btn" @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
        </div>
        <h1>{{ isRecharge ? '充值支付' : '订单支付' }}</h1>
        <div class="countdown" v-if="countdown > 0">
          <el-icon><Clock /></el-icon>
          <span>支付剩余时间 {{ formatTime(countdown) }}</span>
        </div>
      </div>

      <!-- Order Info -->
      <div class="order-info-card">
        <div class="order-header">
          <span class="order-no">{{ isRecharge ? '充值单号' : '订单号' }}: {{ orderInfo.orderNo }}</span>
          <el-tag type="warning" effect="dark" size="small">待支付</el-tag>
        </div>
        <div class="order-detail">
          <div class="space-info">
            <div class="recharge-icon" v-if="isRecharge">
              <el-icon><Wallet /></el-icon>
            </div>
            <img v-else :src="orderInfo.spaceImage || 'https://picsum.photos/120/80?random=1'" alt="space" />
            <div class="info">
              <h3>{{ orderInfo.spaceName }}</h3>
              <p><el-icon><Location /></el-icon> {{ orderInfo.address }}</p>
              <p v-if="!isRecharge"><el-icon><Clock /></el-icon> {{ orderInfo.startTime }} - {{ orderInfo.endTime }}</p>
            </div>
          </div>
          <div class="price-info">
            <span class="label">支付金额</span>
            <span class="amount">¥{{ orderInfo.amount }}</span>
          </div>
        </div>
      </div>

      <!-- Payment Methods (hide balance for recharge) -->
      <div class="payment-methods">
        <h3>选择支付方式</h3>
        <div class="method-list">
          <div class="method-item" :class="{ active: payMethod === 'wechat' }" @click="payMethod = 'wechat'">
            <div class="method-icon wechat">
              <span>微信</span>
            </div>
            <div class="method-info">
              <span class="method-name">微信支付</span>
              <span class="method-desc">推荐使用微信扫码支付</span>
            </div>
            <div class="method-check">
              <el-icon v-if="payMethod === 'wechat'"><CircleCheck /></el-icon>
            </div>
          </div>
          <div class="method-item" :class="{ active: payMethod === 'alipay' }" @click="payMethod = 'alipay'">
            <div class="method-icon alipay">
              <span>支付宝</span>
            </div>
            <div class="method-info">
              <span class="method-name">支付宝</span>
              <span class="method-desc">使用支付宝扫码支付</span>
            </div>
            <div class="method-check">
              <el-icon v-if="payMethod === 'alipay'"><CircleCheck /></el-icon>
            </div>
          </div>
          <div class="method-item" v-if="!isRecharge" :class="{ active: payMethod === 'balance' }" @click="payMethod = 'balance'">
            <div class="method-icon balance">
              <el-icon><Wallet /></el-icon>
            </div>
            <div class="method-info">
              <span class="method-name">余额支付</span>
              <span class="method-desc">当前余额: ¥{{ userBalance }}</span>
            </div>
            <div class="method-check">
              <el-icon v-if="payMethod === 'balance'"><CircleCheck /></el-icon>
            </div>
          </div>
        </div>
      </div>
      <!-- QR Code Section -->
      <div class="qrcode-section" v-if="showQrCode && payMethod !== 'balance'">
        <div class="qrcode-card">
          <div class="qrcode-header">
            <div class="pay-icon" :class="payMethod">
              <span>{{ payMethod === 'wechat' ? '微信' : '支付宝' }}</span>
            </div>
            <span>{{ payMethod === 'wechat' ? '微信' : '支付宝' }}扫码支付</span>
          </div>
          <div class="qrcode-wrapper">
            <div class="qrcode-box">
              <canvas ref="qrcodeCanvas"></canvas>
              <div class="qrcode-overlay" v-if="payStatus === 'success'">
                <el-icon class="success-icon"><CircleCheck /></el-icon>
                <span>支付成功</span>
              </div>
              <div class="qrcode-overlay expired" v-if="countdown <= 0">
                <el-icon><Warning /></el-icon>
                <span>二维码已过期</span>
                <el-button type="primary" size="small" @click="refreshQrCode">刷新二维码</el-button>
              </div>
            </div>
            <p class="qrcode-tip">请使用{{ payMethod === 'wechat' ? '微信' : '支付宝' }}扫描二维码完成支付</p>
          </div>
          <div class="qrcode-amount">
            <span class="label">支付金额</span>
            <span class="value">¥{{ orderInfo.amount }}</span>
          </div>
        </div>
      </div>

      <!-- Balance Pay Button -->
      <div class="balance-pay-section" v-if="payMethod === 'balance'">
        <div class="balance-info">
          <div class="balance-row">
            <span>账户余额</span>
            <span class="balance-value">¥{{ userBalance }}</span>
          </div>
          <div class="balance-row">
            <span>支付金额</span>
            <span class="pay-value">-¥{{ orderInfo.amount }}</span>
          </div>
          <div class="balance-row total">
            <span>支付后余额</span>
            <span>¥{{ (userBalance - orderInfo.amount).toFixed(2) }}</span>
          </div>
        </div>
        <el-button type="primary" class="pay-btn" :disabled="userBalance < orderInfo.amount" @click="handleBalancePay">
          {{ userBalance < orderInfo.amount ? '余额不足' : '确认支付' }}
        </el-button>
        <p class="balance-tip" v-if="userBalance < orderInfo.amount">
          余额不足，请先<router-link to="/wallet">充值</router-link>
        </p>
      </div>

      <!-- Pay Button for QR methods -->
      <div class="action-section" v-if="!showQrCode && payMethod !== 'balance'">
        <el-button type="primary" class="pay-btn" @click="isRecharge ? handleRechargeConfirm() : handleGenerateQrCode()">
          {{ isRecharge ? '确认支付' : '生成支付二维码' }}
        </el-button>
      </div>

      <!-- Payment Tips -->
      <div class="payment-tips">
        <h4><el-icon><InfoFilled /></el-icon> 支付须知</h4>
        <ul>
          <li>请在 {{ Math.floor(countdown / 60) }} 分钟内完成支付，超时订单将自动取消</li>
          <li>支付成功后，请准时到达预约车位</li>
          <li>如需取消订单，请在预约开始前30分钟操作</li>
          <li>如有问题，请联系客服：400-888-8888</li>
        </ul>
      </div>
    </div>

    <!-- Success Dialog -->
    <el-dialog v-model="showSuccessDialog" title="" width="400px" :show-close="false" center class="success-dialog">
      <div class="success-content">
        <div class="success-icon-wrapper">
          <el-icon class="success-icon"><CircleCheck /></el-icon>
        </div>
        <h2>支付成功</h2>
        <p class="success-amount">¥{{ orderInfo.amount }}</p>
        <p class="success-tip">{{ isRecharge ? '充值已到账' : '您的车位预约已确认' }}</p>
        <div class="success-info">
          <div class="info-item">
            <span class="label">{{ isRecharge ? '充值项目' : '车位' }}</span>
            <span class="value">{{ orderInfo.spaceName }}</span>
          </div>
          <div class="info-item" v-if="!isRecharge">
            <span class="label">时间</span>
            <span class="value">{{ orderInfo.startTime }} - {{ orderInfo.endTime }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="goToOrders">{{ isRecharge ? '查看钱包' : '查看订单' }}</el-button>
        <el-button @click="goToHome">返回首页</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Clock, Location, CircleCheck, Wallet, Warning, InfoFilled } from '@element-plus/icons-vue'
import { useWalletStore } from '../stores/wallet'
import QRCode from 'qrcode'

const route = useRoute()
const router = useRouter()
const walletStore = useWalletStore()

const payMethod = ref('wechat')
const showQrCode = ref(false)
const payStatus = ref('pending') // pending, success, failed
const countdown = ref(15 * 60) // 15 minutes
const showSuccessDialog = ref(false)
const qrcodeCanvas = ref(null)
let countdownTimer = null
let checkPaymentTimer = null

const isRecharge = computed(() => route.query.type === 'recharge')
const userBalance = computed(() => walletStore.balance)

const orderInfo = reactive({
  id: route.query.orderId || '1',
  orderNo: route.query.orderNo || 'PK' + Date.now(),
  spaceName: route.query.spaceName || '朝阳区建国路88号地下停车场',
  address: route.query.address || '北京市朝阳区建国路88号',
  startTime: route.query.startTime || '2024-12-30 09:00',
  endTime: route.query.endTime || '2024-12-30 18:00',
  amount: parseFloat(route.query.amount) || 72,
  spaceImage: route.query.spaceImage || ''
})

const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const startCountdown = () => {
  countdownTimer = setInterval(() => {
    if (countdown.value > 0) {
      countdown.value--
    } else {
      clearInterval(countdownTimer)
    }
  }, 1000)
}

const generateQrCode = async () => {
  if (!qrcodeCanvas.value) return
  
  // Generate a mock payment URL
  const paymentUrl = `https://pay.example.com/${payMethod.value}?order=${orderInfo.orderNo}&amount=${orderInfo.amount}&t=${Date.now()}`
  
  try {
    await QRCode.toCanvas(qrcodeCanvas.value, paymentUrl, {
      width: 200,
      margin: 2,
      color: {
        dark: '#000000',
        light: '#ffffff'
      }
    })
  } catch (err) {
    // Fallback: draw a placeholder QR code pattern
    const ctx = qrcodeCanvas.value.getContext('2d')
    qrcodeCanvas.value.width = 200
    qrcodeCanvas.value.height = 200
    
    // White background
    ctx.fillStyle = '#ffffff'
    ctx.fillRect(0, 0, 200, 200)
    
    // Draw QR-like pattern
    ctx.fillStyle = '#000000'
    const size = 10
    for (let i = 0; i < 20; i++) {
      for (let j = 0; j < 20; j++) {
        if (Math.random() > 0.5 || (i < 7 && j < 7) || (i < 7 && j > 12) || (i > 12 && j < 7)) {
          ctx.fillRect(i * size, j * size, size - 1, size - 1)
        }
      }
    }
    
    // Draw position patterns
    const drawPositionPattern = (x, y) => {
      ctx.fillStyle = '#000000'
      ctx.fillRect(x, y, 70, 70)
      ctx.fillStyle = '#ffffff'
      ctx.fillRect(x + 10, y + 10, 50, 50)
      ctx.fillStyle = '#000000'
      ctx.fillRect(x + 20, y + 20, 30, 30)
    }
    
    drawPositionPattern(0, 0)
    drawPositionPattern(130, 0)
    drawPositionPattern(0, 130)
  }
}

const handleGenerateQrCode = () => {
  showQrCode.value = true
  setTimeout(() => {
    generateQrCode()
    startCheckPayment()
  }, 100)
}

const startCheckPayment = () => {
  // Simulate payment check - in real app, this would poll the server
  checkPaymentTimer = setTimeout(() => {
    // Simulate successful payment after 15 seconds for demo
    // Update wallet balance based on payment type
    if (isRecharge.value) {
      walletStore.recharge(orderInfo.amount)
    } else {
      walletStore.pay(orderInfo.amount, orderInfo.spaceName)
    }
    payStatus.value = 'success'
    showSuccessDialog.value = true
    clearInterval(countdownTimer)
  }, 15000)
}

const refreshQrCode = () => {
  countdown.value = 15 * 60
  startCountdown()
  generateQrCode()
}

const handleBalancePay = () => {
  if (userBalance.value < orderInfo.amount) {
    ElMessage.warning('余额不足，请先充值')
    return
  }
  
  ElMessage.success('支付处理中...')
  setTimeout(() => {
    walletStore.pay(orderInfo.amount, orderInfo.spaceName)
    payStatus.value = 'success'
    showSuccessDialog.value = true
  }, 1500)
}

const handleRechargeConfirm = () => {
  ElMessage.success('支付处理中...')
  setTimeout(() => {
    walletStore.recharge(orderInfo.amount)
    payStatus.value = 'success'
    showSuccessDialog.value = true
    clearInterval(countdownTimer)
  }, 1500)
}

const handleBack = () => {
  router.back()
}

const goToOrders = () => {
  if (isRecharge.value) {
    router.push('/wallet')
  } else {
    router.push('/my-orders')
  }
}

const goToHome = () => {
  router.push('/')
}

onMounted(() => {
  startCountdown()
})

onUnmounted(() => {
  if (countdownTimer) clearInterval(countdownTimer)
  if (checkPaymentTimer) clearTimeout(checkPaymentTimer)
})
</script>

<style lang="scss" scoped>
.payment-page {
  min-height: 100vh;
  background: #0a0e27;
  padding: 40px 20px;
}

.payment-container {
  max-width: 800px;
  margin: 0 auto;
}

.payment-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 32px;
  
  .back-btn {
    width: 44px;
    height: 44px;
    border-radius: 12px;
    background: rgba(0, 212, 255, 0.1);
    border: 1px solid rgba(0, 212, 255, 0.2);
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.3s;
    
    .el-icon {
      font-size: 20px;
      color: #00d4ff;
    }
    
    &:hover {
      background: rgba(0, 212, 255, 0.2);
    }
  }
  
  h1 {
    flex: 1;
    font-size: 24px;
    color: #fff;
  }
  
  .countdown {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 10px 20px;
    background: rgba(245, 158, 11, 0.1);
    border: 1px solid rgba(245, 158, 11, 0.3);
    border-radius: 12px;
    
    .el-icon {
      color: #f59e0b;
    }
    
    span {
      color: #f59e0b;
      font-weight: 600;
    }
  }
}

.order-info-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 24px;
  
  .order-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid rgba(0, 212, 255, 0.1);
    
    .order-no {
      color: rgba(255, 255, 255, 0.6);
      font-size: 14px;
    }
  }
  
  .order-detail {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .space-info {
    display: flex;
    gap: 16px;
    
    img {
      width: 120px;
      height: 80px;
      border-radius: 12px;
      object-fit: cover;
    }
    
    .recharge-icon {
      width: 120px;
      height: 80px;
      border-radius: 12px;
      background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      
      .el-icon {
        font-size: 40px;
        color: #fff;
      }
    }
    
    .info {
      h3 {
        font-size: 16px;
        color: #fff;
        margin-bottom: 8px;
      }
      
      p {
        display: flex;
        align-items: center;
        gap: 6px;
        color: rgba(255, 255, 255, 0.5);
        font-size: 13px;
        margin-bottom: 4px;
        
        .el-icon {
          color: #00d4ff;
        }
      }
    }
  }
  
  .price-info {
    text-align: right;
    
    .label {
      display: block;
      color: rgba(255, 255, 255, 0.5);
      font-size: 13px;
      margin-bottom: 8px;
    }
    
    .amount {
      font-size: 32px;
      font-weight: 700;
      background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }
}

.payment-methods {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 24px;
  
  h3 {
    color: #fff;
    font-size: 16px;
    margin-bottom: 20px;
  }
}

.method-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.method-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  background: rgba(0, 212, 255, 0.03);
  border: 1px solid rgba(0, 212, 255, 0.1);
  border-radius: 14px;
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    background: rgba(0, 212, 255, 0.08);
  }
  
  &.active {
    background: rgba(0, 212, 255, 0.1);
    border-color: #00d4ff;
  }
  
  .method-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 12px;
    font-weight: 600;
    color: #fff;
    
    &.wechat {
      background: #07c160;
    }
    
    &.alipay {
      background: #1677ff;
    }
    
    &.balance {
      background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
      
      .el-icon {
        font-size: 24px;
      }
    }
  }
  
  .method-info {
    flex: 1;
    
    .method-name {
      display: block;
      color: #fff;
      font-size: 15px;
      font-weight: 600;
      margin-bottom: 4px;
    }
    
    .method-desc {
      font-size: 13px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
  
  .method-check {
    .el-icon {
      font-size: 24px;
      color: #00d4ff;
    }
  }
}

.qrcode-section {
  margin-bottom: 24px;
}

.qrcode-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 32px;
  text-align: center;
  
  .qrcode-header {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12px;
    margin-bottom: 24px;
    
    .pay-icon {
      width: 32px;
      height: 32px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 10px;
      color: #fff;
      
      &.wechat {
        background: #07c160;
      }
      
      &.alipay {
        background: #1677ff;
      }
    }
    
    span {
      color: #fff;
      font-size: 18px;
      font-weight: 600;
    }
  }
  
  .qrcode-wrapper {
    margin-bottom: 24px;
  }
  
  .qrcode-box {
    display: inline-block;
    padding: 16px;
    background: #fff;
    border-radius: 16px;
    position: relative;
    
    canvas {
      display: block;
    }
    
    .qrcode-overlay {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: rgba(255, 255, 255, 0.95);
      border-radius: 16px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      gap: 12px;
      
      .success-icon {
        font-size: 48px;
        color: #10b981;
      }
      
      span {
        color: #10b981;
        font-size: 16px;
        font-weight: 600;
      }
      
      &.expired {
        .el-icon {
          font-size: 48px;
          color: #ef4444;
        }
        
        span {
          color: #ef4444;
        }
      }
    }
  }
  
  .qrcode-tip {
    color: rgba(255, 255, 255, 0.5);
    font-size: 14px;
    margin-top: 16px;
  }
  
  .qrcode-amount {
    padding-top: 24px;
    border-top: 1px solid rgba(0, 212, 255, 0.1);
    
    .label {
      color: rgba(255, 255, 255, 0.5);
      font-size: 14px;
      margin-right: 12px;
    }
    
    .value {
      font-size: 28px;
      font-weight: 700;
      color: #00d4ff;
    }
  }
}

.balance-pay-section {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 24px;
  
  .balance-info {
    margin-bottom: 24px;
  }
  
  .balance-row {
    display: flex;
    justify-content: space-between;
    padding: 12px 0;
    color: rgba(255, 255, 255, 0.7);
    font-size: 15px;
    
    &.total {
      border-top: 1px solid rgba(0, 212, 255, 0.1);
      margin-top: 8px;
      padding-top: 16px;
      font-weight: 600;
      color: #fff;
    }
    
    .balance-value {
      color: #00d4ff;
      font-weight: 600;
    }
    
    .pay-value {
      color: #ef4444;
      font-weight: 600;
    }
  }
  
  .balance-tip {
    text-align: center;
    margin-top: 16px;
    color: rgba(255, 255, 255, 0.5);
    font-size: 14px;
    
    a {
      color: #00d4ff;
      text-decoration: none;
    }
  }
}

.action-section {
  margin-bottom: 24px;
}

.pay-btn {
  width: 100%;
  height: 52px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
  border: none;
  border-radius: 14px;
}

.payment-tips {
  background: rgba(0, 212, 255, 0.05);
  border: 1px solid rgba(0, 212, 255, 0.1);
  border-radius: 16px;
  padding: 20px;
  
  h4 {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #00d4ff;
    font-size: 14px;
    margin-bottom: 12px;
  }
  
  ul {
    list-style: none;
    padding: 0;
    margin: 0;
    
    li {
      color: rgba(255, 255, 255, 0.5);
      font-size: 13px;
      padding: 6px 0;
      padding-left: 16px;
      position: relative;
      
      &::before {
        content: '•';
        position: absolute;
        left: 0;
        color: #00d4ff;
      }
    }
  }
}

// Success Dialog
:deep(.success-dialog) {
  .el-dialog {
    background: rgba(19, 26, 53, 0.98);
    border: 1px solid rgba(0, 212, 255, 0.2);
    border-radius: 24px;
  }
  
  .el-dialog__header {
    display: none;
  }
  
  .el-dialog__body {
    padding: 40px 32px 24px;
  }
}

.success-content {
  text-align: center;
  
  .success-icon-wrapper {
    width: 80px;
    height: 80px;
    margin: 0 auto 20px;
    background: rgba(16, 185, 129, 0.1);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .success-icon {
      font-size: 48px;
      color: #10b981;
    }
  }
  
  h2 {
    color: #fff;
    font-size: 24px;
    margin-bottom: 8px;
  }
  
  .success-amount {
    font-size: 36px;
    font-weight: 700;
    color: #10b981;
    margin-bottom: 8px;
  }
  
  .success-tip {
    color: rgba(255, 255, 255, 0.5);
    margin-bottom: 24px;
  }
  
  .success-info {
    background: rgba(0, 212, 255, 0.05);
    border-radius: 12px;
    padding: 16px;
    
    .info-item {
      display: flex;
      justify-content: space-between;
      padding: 8px 0;
      
      .label {
        color: rgba(255, 255, 255, 0.5);
        font-size: 14px;
      }
      
      .value {
        color: #fff;
        font-size: 14px;
      }
    }
  }
}
</style>
