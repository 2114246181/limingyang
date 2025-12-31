<template>
  <div class="wallet-page">
    <div class="page-header">
      <h1>我的钱包</h1>
      <p>管理您的账户余额和交易记录</p>
    </div>

    <div class="wallet-grid">
      <!-- Balance Card -->
      <div class="balance-card">
        <div class="balance-bg"></div>
        <div class="balance-content">
          <div class="balance-header">
            <span class="label">账户余额</span>
            <el-icon class="eye-icon" @click="showBalance = !showBalance">
              <View v-if="showBalance" />
              <Hide v-else />
            </el-icon>
          </div>
          <div class="balance-amount">
            <span class="currency">¥</span>
            <span class="amount">{{ showBalance ? walletStore.formattedBalance : '****' }}</span>
          </div>
          <div class="balance-actions">
            <button class="action-btn" @click="showRechargeDialog = true">
              <el-icon><Plus /></el-icon>
              充值
            </button>
            <button class="action-btn" @click="showWithdrawDialog = true">
              <el-icon><Download /></el-icon>
              提现
            </button>
          </div>
        </div>
      </div>

      <!-- Quick Stats -->
      <div class="quick-stats">
        <div class="stat-item">
          <div class="stat-icon income">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">¥{{ walletStore.monthIncome.toFixed(2) }}</span>
            <span class="stat-label">本月收入</span>
          </div>
        </div>
        <div class="stat-item">
          <div class="stat-icon expense">
            <el-icon><Minus /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">¥{{ walletStore.monthExpense.toFixed(2) }}</span>
            <span class="stat-label">本月支出</span>
          </div>
        </div>
        <div class="stat-item">
          <div class="stat-icon pending">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">¥{{ walletStore.pendingAmount.toFixed(2) }}</span>
            <span class="stat-label">待结算</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Payment Methods -->
    <div class="section-card">
      <div class="section-header">
        <h2>支付方式</h2>
        <button class="add-btn">
          <el-icon><Plus /></el-icon>
          添加
        </button>
      </div>
      <div class="payment-methods">
        <div class="payment-item">
          <div class="payment-icon wechat">
            <span>微信</span>
          </div>
          <div class="payment-info">
            <span class="payment-name">微信支付</span>
            <span class="payment-desc">已绑定</span>
          </div>
          <el-tag type="success" size="small">默认</el-tag>
        </div>
        <div class="payment-item">
          <div class="payment-icon alipay">
            <span>支付宝</span>
          </div>
          <div class="payment-info">
            <span class="payment-name">支付宝</span>
            <span class="payment-desc">已绑定</span>
          </div>
        </div>
        <div class="payment-item">
          <div class="payment-icon bank">
            <span>银行卡</span>
          </div>
          <div class="payment-info">
            <span class="payment-name">招商银行</span>
            <span class="payment-desc">尾号 8888</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Transaction History -->
    <div class="section-card">
      <div class="section-header">
        <h2>交易记录</h2>
        <div class="filter-tabs">
          <button class="tab" :class="{ active: transactionType === 'all' }" @click="transactionType = 'all'">全部</button>
          <button class="tab" :class="{ active: transactionType === 'income' }" @click="transactionType = 'income'">收入</button>
          <button class="tab" :class="{ active: transactionType === 'expense' }" @click="transactionType = 'expense'">支出</button>
        </div>
      </div>
      <div class="transaction-list">
        <div class="transaction-item" v-for="(item, index) in filteredTransactions" :key="index">
          <div class="transaction-icon" :class="item.type">
            <el-icon v-if="item.type === 'income'"><Plus /></el-icon>
            <el-icon v-else><Minus /></el-icon>
          </div>
          <div class="transaction-info">
            <span class="transaction-title">{{ item.title }}</span>
            <span class="transaction-time">{{ item.time }}</span>
          </div>
          <div class="transaction-amount" :class="item.type">
            {{ item.type === 'income' ? '+' : '-' }}¥{{ item.amount.toFixed(2) }}
          </div>
        </div>
      </div>
      <div class="load-more">
        <button>查看更多</button>
      </div>
    </div>

    <!-- Recharge Dialog -->
    <el-dialog v-model="showRechargeDialog" title="账户充值" width="480px" class="tech-dialog">
      <div class="recharge-form">
        <div class="amount-presets">
          <button v-for="amount in [50, 100, 200, 500]" :key="amount" 
                  class="preset-btn" :class="{ active: rechargeAmount === amount && !isCustom }"
                  @click="rechargeAmount = amount; isCustom = false; customAmount = ''">
            ¥{{ amount }}
          </button>
          <button class="preset-btn" :class="{ active: isCustom }" @click="isCustom = true">
            自定义
          </button>
        </div>
        <div class="custom-amount" v-if="isCustom">
          <span class="currency">¥</span>
          <input type="number" v-model="customAmount" placeholder="输入任意金额" min="1" />
        </div>
        <div class="payment-select">
          <p>选择支付方式</p>
          <div class="payment-options">
            <div class="payment-option" :class="{ active: payMethod === 'wechat' }" @click="payMethod = 'wechat'">
              <span class="icon wechat">微信</span>
              <span>微信支付</span>
            </div>
            <div class="payment-option" :class="{ active: payMethod === 'alipay' }" @click="payMethod = 'alipay'">
              <span class="icon alipay">支付宝</span>
              <span>支付宝</span>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showRechargeDialog = false">取消</el-button>
        <el-button type="primary" @click="handleRecharge">确认充值</el-button>
      </template>
    </el-dialog>

    <!-- Withdraw Dialog -->
    <el-dialog v-model="showWithdrawDialog" title="申请提现" width="480px" class="tech-dialog">
      <div class="withdraw-form">
        <div class="available-balance">
          <span class="label">可提现金额</span>
          <span class="value">¥{{ walletStore.balance.toFixed(2) }}</span>
        </div>
        <div class="custom-amount">
          <span class="currency">¥</span>
          <input type="number" v-model="withdrawAmount" placeholder="输入提现金额" />
          <button class="all-btn" @click="withdrawAmount = walletStore.balance">全部提现</button>
        </div>
        <div class="withdraw-tips">
          <p>• 提现将在1-3个工作日内到账</p>
          <p>• 提现手续费：0元</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="showWithdrawDialog = false">取消</el-button>
        <el-button type="primary" @click="handleWithdraw">确认提现</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View, Hide, Plus, Download, TrendCharts, Minus, Clock } from '@element-plus/icons-vue'
import { useWalletStore } from '../stores/wallet'

const router = useRouter()
const walletStore = useWalletStore()

const showBalance = ref(true)
const showRechargeDialog = ref(false)
const showWithdrawDialog = ref(false)
const rechargeAmount = ref(100)
const customAmount = ref('')
const isCustom = ref(false)
const withdrawAmount = ref(0)
const payMethod = ref('wechat')
const transactionType = ref('all')

const filteredTransactions = computed(() => {
  if (transactionType.value === 'all') {
    return walletStore.transactions
  }
  return walletStore.transactions.filter(t => t.type === transactionType.value)
})

const handleRecharge = () => {
  const finalAmount = isCustom.value ? parseFloat(customAmount.value) : rechargeAmount.value
  if (!finalAmount || finalAmount <= 0) {
    ElMessage.warning('请输入有效的充值金额')
    return
  }
  showRechargeDialog.value = false
  router.push({
    path: '/payment',
    query: {
      type: 'recharge',
      orderId: Date.now(),
      orderNo: 'RC' + Date.now(),
      spaceName: '账户充值',
      address: '充值到钱包余额',
      startTime: new Date().toLocaleString(),
      endTime: '-',
      amount: finalAmount
    }
  })
  // 重置状态
  isCustom.value = false
  customAmount.value = ''
  rechargeAmount.value = 100
}

const handleWithdraw = () => {
  if (withdrawAmount.value <= 0) {
    ElMessage.warning('请输入有效的提现金额')
    return
  }
  if (withdrawAmount.value > walletStore.balance) {
    ElMessage.warning('提现金额不能超过可用余额')
    return
  }
  walletStore.withdraw(withdrawAmount.value)
  ElMessage.success('提现申请已提交')
  showWithdrawDialog.value = false
  withdrawAmount.value = 0
}
</script>

<style lang="scss" scoped>
.wallet-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 32px;
  
  h1 {
    font-size: 28px;
    color: #fff;
    margin-bottom: 8px;
  }
  
  p {
    color: rgba(255, 255, 255, 0.5);
  }
}

.wallet-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
  margin-bottom: 32px;
}

.balance-card {
  background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
  border-radius: 24px;
  padding: 32px;
  position: relative;
  overflow: hidden;
  
  .balance-bg {
    position: absolute;
    top: -50%;
    right: -20%;
    width: 300px;
    height: 300px;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 50%;
  }
  
  .balance-content {
    position: relative;
    z-index: 1;
  }
  
  .balance-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 16px;
    
    .label {
      color: rgba(255, 255, 255, 0.8);
      font-size: 14px;
    }
    
    .eye-icon {
      cursor: pointer;
      color: rgba(255, 255, 255, 0.8);
    }
  }
  
  .balance-amount {
    margin-bottom: 32px;
    
    .currency {
      font-size: 24px;
      color: #fff;
      margin-right: 4px;
    }
    
    .amount {
      font-size: 48px;
      font-weight: 700;
      color: #fff;
    }
  }
  
  .balance-actions {
    display: flex;
    gap: 16px;
    
    .action-btn {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      padding: 14px;
      background: rgba(255, 255, 255, 0.2);
      border: none;
      border-radius: 12px;
      color: #fff;
      font-size: 15px;
      font-weight: 600;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        background: rgba(255, 255, 255, 0.3);
      }
    }
  }
}

.quick-stats {
  display: flex;
  flex-direction: column;
  gap: 16px;
  
  .stat-item {
    display: flex;
    align-items: center;
    gap: 16px;
    background: rgba(19, 26, 53, 0.8);
    border: 1px solid rgba(0, 212, 255, 0.15);
    border-radius: 16px;
    padding: 20px;
    
    .stat-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      
      .el-icon {
        font-size: 20px;
        color: #fff;
      }
      
      &.income {
        background: linear-gradient(135deg, #10b981 0%, #059669 100%);
      }
      
      &.expense {
        background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
      }
      
      &.pending {
        background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
      }
    }
    
    .stat-info {
      .stat-value {
        display: block;
        font-size: 20px;
        font-weight: 700;
        color: #fff;
      }
      
      .stat-label {
        color: rgba(255, 255, 255, 0.5);
        font-size: 13px;
      }
    }
  }
}

.section-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 24px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  
  h2 {
    font-size: 18px;
    color: #fff;
  }
  
  .add-btn {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 8px 16px;
    background: rgba(0, 212, 255, 0.1);
    border: 1px solid rgba(0, 212, 255, 0.3);
    border-radius: 8px;
    color: #00d4ff;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      background: rgba(0, 212, 255, 0.2);
    }
  }
  
  .filter-tabs {
    display: flex;
    gap: 8px;
    
    .tab {
      padding: 8px 16px;
      background: transparent;
      border: 1px solid rgba(0, 212, 255, 0.2);
      border-radius: 8px;
      color: rgba(255, 255, 255, 0.6);
      cursor: pointer;
      transition: all 0.3s;
      
      &.active, &:hover {
        background: rgba(0, 212, 255, 0.15);
        border-color: #00d4ff;
        color: #00d4ff;
      }
    }
  }
}

.payment-methods {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.payment-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(0, 212, 255, 0.05);
  border-radius: 12px;
  
  .payment-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 12px;
    font-weight: 600;
    color: #fff;
    
    &.wechat { background: #07c160; }
    &.alipay { background: #1677ff; }
    &.bank { background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%); }
  }
  
  .payment-info {
    flex: 1;
    
    .payment-name {
      display: block;
      color: #fff;
      font-weight: 600;
    }
    
    .payment-desc {
      color: rgba(255, 255, 255, 0.5);
      font-size: 13px;
    }
  }
}

.transaction-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.transaction-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(0, 212, 255, 0.03);
  border-radius: 12px;
  
  .transaction-icon {
    width: 40px;
    height: 40px;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .el-icon {
      font-size: 16px;
      color: #fff;
    }
    
    &.income {
      background: rgba(16, 185, 129, 0.2);
      .el-icon { color: #10b981; }
    }
    
    &.expense {
      background: rgba(239, 68, 68, 0.2);
      .el-icon { color: #ef4444; }
    }
  }
  
  .transaction-info {
    flex: 1;
    
    .transaction-title {
      display: block;
      color: #fff;
      font-size: 14px;
    }
    
    .transaction-time {
      color: rgba(255, 255, 255, 0.4);
      font-size: 12px;
    }
  }
  
  .transaction-amount {
    font-size: 16px;
    font-weight: 600;
    
    &.income { color: #10b981; }
    &.expense { color: #ef4444; }
  }
}

.load-more {
  text-align: center;
  margin-top: 20px;
  
  button {
    padding: 10px 32px;
    background: transparent;
    border: 1px solid rgba(0, 212, 255, 0.3);
    border-radius: 8px;
    color: #00d4ff;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      background: rgba(0, 212, 255, 0.1);
    }
  }
}

:deep(.el-dialog) {
  background: rgba(19, 26, 53, 0.98);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 20px;
  
  .el-dialog__header {
    border-bottom: 1px solid rgba(0, 212, 255, 0.1);
    padding: 20px 24px;
    
    .el-dialog__title {
      color: #fff;
    }
  }
  
  .el-dialog__body {
    padding: 24px;
  }
}

.recharge-form, .withdraw-form {
  .amount-presets {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 12px;
    margin-bottom: 20px;
    
    .preset-btn {
      padding: 16px;
      background: rgba(0, 212, 255, 0.05);
      border: 1px solid rgba(0, 212, 255, 0.2);
      border-radius: 12px;
      color: #fff;
      font-size: 16px;
      font-weight: 600;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover, &.active {
        background: rgba(0, 212, 255, 0.15);
        border-color: #00d4ff;
        color: #00d4ff;
      }
    }
  }
  
  .available-balance {
    display: flex;
    justify-content: space-between;
    padding: 16px;
    background: rgba(0, 212, 255, 0.1);
    border-radius: 12px;
    margin-bottom: 20px;
    
    .label {
      color: rgba(255, 255, 255, 0.7);
    }
    
    .value {
      font-size: 20px;
      font-weight: 700;
      color: #00d4ff;
    }
  }
  
  .custom-amount {
    display: flex;
    align-items: center;
    gap: 8px;
    background: rgba(255, 255, 255, 0.05);
    border: 1px solid rgba(0, 212, 255, 0.2);
    border-radius: 12px;
    padding: 16px;
    margin-bottom: 24px;
    
    .currency {
      font-size: 24px;
      color: #00d4ff;
    }
    
    input {
      flex: 1;
      background: none;
      border: none;
      outline: none;
      color: #fff;
      font-size: 24px;
      font-weight: 600;
    }
    
    .all-btn {
      padding: 8px 16px;
      background: rgba(0, 212, 255, 0.2);
      border: none;
      border-radius: 8px;
      color: #00d4ff;
      cursor: pointer;
      font-size: 13px;
    }
  }
  
  .payment-select {
    p {
      color: rgba(255, 255, 255, 0.7);
      margin-bottom: 12px;
    }
    
    .payment-options {
      display: flex;
      gap: 12px;
      
      .payment-option {
        flex: 1;
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 16px;
        background: rgba(0, 212, 255, 0.05);
        border: 1px solid rgba(0, 212, 255, 0.2);
        border-radius: 12px;
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover, &.active {
          border-color: #00d4ff;
          background: rgba(0, 212, 255, 0.1);
        }
        
        .icon {
          width: 36px;
          height: 36px;
          border-radius: 8px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 10px;
          color: #fff;
          
          &.wechat { background: #07c160; }
          &.alipay { background: #1677ff; }
        }
        
        span:last-child {
          color: #fff;
        }
      }
    }
  }
  
  .withdraw-tips {
    padding: 16px;
    background: rgba(245, 158, 11, 0.1);
    border-radius: 12px;
    
    p {
      color: rgba(255, 255, 255, 0.6);
      font-size: 13px;
      margin-bottom: 6px;
      
      &:last-child {
        margin-bottom: 0;
      }
    }
  }
}
</style>
