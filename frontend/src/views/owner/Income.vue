<template>
  <div class="income-page">
    <div class="page-header">
      <h1>收益中心</h1>
      <p>查看和管理您的车位收益</p>
    </div>

    <!-- Income Overview -->
    <div class="income-overview">
      <div class="main-balance">
        <div class="balance-card">
          <div class="balance-bg"></div>
          <div class="balance-content">
            <span class="balance-label">可提现余额</span>
            <div class="balance-amount">
              <span class="currency">¥</span>
              <span class="amount">{{ balance.available }}</span>
            </div>
            <div class="balance-actions">
              <el-button type="primary" @click="showWithdrawDialog = true">立即提现</el-button>
              <el-button plain>提现记录</el-button>
            </div>
          </div>
        </div>
      </div>
      <div class="income-stats">
        <div class="stat-card">
          <div class="stat-header">
            <span class="stat-label">今日收入</span>
            <span class="stat-trend up">+15%</span>
          </div>
          <span class="stat-value">¥{{ income.today }}</span>
          <div class="stat-chart">
            <div class="mini-bar" v-for="i in 7" :key="i" :style="{ height: Math.random() * 100 + '%' }"></div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-header">
            <span class="stat-label">本周收入</span>
            <span class="stat-trend up">+8%</span>
          </div>
          <span class="stat-value">¥{{ income.week }}</span>
          <div class="stat-chart">
            <div class="mini-bar" v-for="i in 7" :key="i" :style="{ height: Math.random() * 100 + '%' }"></div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-header">
            <span class="stat-label">本月收入</span>
            <span class="stat-trend up">+23%</span>
          </div>
          <span class="stat-value">¥{{ income.month }}</span>
          <div class="stat-chart">
            <div class="mini-bar" v-for="i in 7" :key="i" :style="{ height: Math.random() * 100 + '%' }"></div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-header">
            <span class="stat-label">累计收入</span>
          </div>
          <span class="stat-value total">¥{{ income.total }}</span>
          <div class="stat-chart">
            <div class="mini-bar" v-for="i in 7" :key="i" :style="{ height: Math.random() * 100 + '%' }"></div>
          </div>
        </div>
      </div>
    </div>

    <!-- Charts Section -->
    <div class="charts-section">
      <div class="chart-card">
        <div class="chart-header">
          <h3>收入趋势</h3>
          <div class="chart-tabs">
            <button :class="{ active: chartPeriod === 'week' }" @click="chartPeriod = 'week'">近7天</button>
            <button :class="{ active: chartPeriod === 'month' }" @click="chartPeriod = 'month'">近30天</button>
            <button :class="{ active: chartPeriod === 'year' }" @click="chartPeriod = 'year'">近一年</button>
          </div>
        </div>
        <div class="chart-content">
          <div class="chart-placeholder">
            <div class="chart-bars">
              <div class="bar-item" v-for="(item, index) in chartData" :key="index">
                <div class="bar" :style="{ height: item.value + '%' }">
                  <span class="bar-value">¥{{ item.amount }}</span>
                </div>
                <span class="bar-label">{{ item.label }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="chart-card small">
        <div class="chart-header">
          <h3>车位收入占比</h3>
        </div>
        <div class="pie-chart">
          <div class="pie-visual">
            <div class="pie-ring"></div>
            <div class="pie-center">
              <span class="pie-total">¥{{ income.month }}</span>
              <span class="pie-label">本月总收入</span>
            </div>
          </div>
          <div class="pie-legend">
            <div class="legend-item" v-for="(item, index) in pieData" :key="index">
              <span class="legend-color" :style="{ background: item.color }"></span>
              <span class="legend-name">{{ item.name }}</span>
              <span class="legend-value">{{ item.percent }}%</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Income Records -->
    <div class="records-section">
      <div class="section-header">
        <h3>收入明细</h3>
        <div class="filter-actions">
          <el-select v-model="recordFilter" placeholder="筛选类型" style="width: 140px">
            <el-option label="全部" value="" />
            <el-option label="订单收入" value="order" />
            <el-option label="提现" value="withdraw" />
          </el-select>
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" />
        </div>
      </div>
      <div class="records-list">
        <div class="record-item" v-for="(record, index) in incomeRecords" :key="index">
          <div class="record-icon" :class="record.type">
            <el-icon v-if="record.type === 'order'"><Ticket /></el-icon>
            <el-icon v-else><Download /></el-icon>
          </div>
          <div class="record-info">
            <span class="record-title">{{ record.title }}</span>
            <span class="record-desc">{{ record.desc }}</span>
          </div>
          <div class="record-time">{{ record.time }}</div>
          <div class="record-amount" :class="record.type">
            {{ record.type === 'order' ? '+' : '-' }}¥{{ record.amount }}
          </div>
        </div>
      </div>
      <div class="load-more">
        <el-button plain>加载更多</el-button>
      </div>
    </div>

    <!-- Withdraw Dialog -->
    <el-dialog v-model="showWithdrawDialog" title="申请提现" width="480px">
      <div class="withdraw-form">
        <div class="available-balance">
          <span class="label">可提现金额</span>
          <span class="value">¥{{ balance.available }}</span>
        </div>
        <div class="withdraw-amount">
          <label>提现金额</label>
          <div class="amount-input">
            <span class="currency">¥</span>
            <input type="number" v-model="withdrawAmount" placeholder="请输入提现金额" />
            <button class="all-btn" @click="withdrawAmount = balance.available">全部提现</button>
          </div>
        </div>
        <div class="withdraw-method">
          <label>提现方式</label>
          <div class="method-options">
            <div class="method-item" :class="{ active: withdrawMethod === 'wechat' }" @click="withdrawMethod = 'wechat'">
              <span class="method-icon wechat">微信</span>
              <span>微信钱包</span>
            </div>
            <div class="method-item" :class="{ active: withdrawMethod === 'alipay' }" @click="withdrawMethod = 'alipay'">
              <span class="method-icon alipay">支付宝</span>
              <span>支付宝</span>
            </div>
            <div class="method-item" :class="{ active: withdrawMethod === 'bank' }" @click="withdrawMethod = 'bank'">
              <span class="method-icon bank">银行</span>
              <span>银行卡</span>
            </div>
          </div>
        </div>
        <div class="withdraw-tips">
          <p>• 提现申请将在1-3个工作日内处理</p>
          <p>• 单笔提现最低10元，最高50000元</p>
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
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Ticket, Download } from '@element-plus/icons-vue'

const showWithdrawDialog = ref(false)
const chartPeriod = ref('week')
const recordFilter = ref('')
const dateRange = ref([])
const withdrawAmount = ref('')
const withdrawMethod = ref('wechat')

const balance = reactive({ available: 3580.50, pending: 420.00 })
const income = reactive({ today: 256, week: 1680, month: 5280, total: 28650 })

const chartData = [
  { label: '周一', value: 60, amount: 180 },
  { label: '周二', value: 80, amount: 240 },
  { label: '周三', value: 45, amount: 135 },
  { label: '周四', value: 90, amount: 270 },
  { label: '周五', value: 100, amount: 300 },
  { label: '周六', value: 75, amount: 225 },
  { label: '周日', value: 85, amount: 255 }
]

const pieData = [
  { name: '朝阳区建国路88号', percent: 45, color: '#00d4ff' },
  { name: '海淀区中关村科技园', percent: 30, color: '#7c3aed' },
  { name: '西城区金融街购物中心', percent: 25, color: '#10b981' }
]

const incomeRecords = ref([
  { type: 'order', title: '订单收入', desc: '朝阳区建国路88号 · 张先生', time: '2024-12-30 18:30', amount: 72 },
  { type: 'order', title: '订单收入', desc: '海淀区中关村科技园 · 李女士', time: '2024-12-30 16:00', amount: 60 },
  { type: 'withdraw', title: '提现到微信', desc: '提现申请已处理', time: '2024-12-29 10:00', amount: 500 },
  { type: 'order', title: '订单收入', desc: '西城区金融街购物中心 · 王先生', time: '2024-12-29 09:30', amount: 96 },
  { type: 'order', title: '订单收入', desc: '朝阳区建国路88号 · 赵女士', time: '2024-12-28 20:00', amount: 48 }
])

const handleWithdraw = () => {
  if (!withdrawAmount.value || withdrawAmount.value <= 0) {
    ElMessage.warning('请输入有效的提现金额')
    return
  }
  ElMessage.success('提现申请已提交')
  showWithdrawDialog.value = false
}
</script>

<style lang="scss" scoped>
.income-page {
  max-width: 1400px;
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

.income-overview {
  display: grid;
  grid-template-columns: 400px 1fr;
  gap: 24px;
  margin-bottom: 32px;
}

.balance-card {
  background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
  border-radius: 24px;
  padding: 32px;
  position: relative;
  overflow: hidden;
  height: 100%;
  
  .balance-bg {
    position: absolute;
    top: -50%;
    right: -30%;
    width: 300px;
    height: 300px;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 50%;
  }
  
  .balance-content {
    position: relative;
    z-index: 1;
  }
  
  .balance-label {
    color: rgba(255, 255, 255, 0.8);
    font-size: 14px;
  }
  
  .balance-amount {
    margin: 16px 0 32px;
    
    .currency {
      font-size: 24px;
      color: #fff;
    }
    
    .amount {
      font-size: 48px;
      font-weight: 700;
      color: #fff;
    }
  }
  
  .balance-actions {
    display: flex;
    gap: 12px;
    
    .el-button {
      flex: 1;
    }
  }
}

.income-stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.stat-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 16px;
  padding: 20px;
  
  .stat-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
    
    .stat-label {
      color: rgba(255, 255, 255, 0.6);
      font-size: 13px;
    }
    
    .stat-trend {
      padding: 2px 8px;
      border-radius: 10px;
      font-size: 11px;
      font-weight: 600;
      
      &.up {
        background: rgba(16, 185, 129, 0.2);
        color: #10b981;
      }
    }
  }
  
  .stat-value {
    font-size: 28px;
    font-weight: 700;
    color: #fff;
    
    &.total {
      background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }
  
  .stat-chart {
    display: flex;
    align-items: flex-end;
    gap: 4px;
    height: 40px;
    margin-top: 12px;
    
    .mini-bar {
      flex: 1;
      background: linear-gradient(180deg, #00d4ff 0%, rgba(0, 212, 255, 0.2) 100%);
      border-radius: 2px;
      min-height: 4px;
    }
  }
}

.charts-section {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 24px;
  margin-bottom: 32px;
}

.chart-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  
  .chart-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    
    h3 {
      color: #fff;
      font-size: 18px;
    }
    
    .chart-tabs {
      display: flex;
      gap: 8px;
      
      button {
        padding: 6px 14px;
        background: transparent;
        border: 1px solid rgba(0, 212, 255, 0.2);
        border-radius: 8px;
        color: rgba(255, 255, 255, 0.6);
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover, &.active {
          background: rgba(0, 212, 255, 0.15);
          border-color: #00d4ff;
          color: #00d4ff;
        }
      }
    }
  }
}

.chart-bars {
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  height: 200px;
  padding: 20px 0;
  
  .bar-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    
    .bar {
      width: 40px;
      background: linear-gradient(180deg, #00d4ff 0%, rgba(0, 212, 255, 0.3) 100%);
      border-radius: 6px 6px 0 0;
      position: relative;
      transition: all 0.3s;
      
      &:hover {
        background: linear-gradient(180deg, #7c3aed 0%, rgba(124, 58, 237, 0.3) 100%);
        
        .bar-value {
          opacity: 1;
        }
      }
      
      .bar-value {
        position: absolute;
        top: -24px;
        left: 50%;
        transform: translateX(-50%);
        font-size: 12px;
        color: #00d4ff;
        white-space: nowrap;
        opacity: 0;
        transition: opacity 0.3s;
      }
    }
    
    .bar-label {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.pie-chart {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24px;
}

.pie-visual {
  position: relative;
  width: 160px;
  height: 160px;
  
  .pie-ring {
    width: 100%;
    height: 100%;
    border-radius: 50%;
    background: conic-gradient(#00d4ff 0% 45%, #7c3aed 45% 75%, #10b981 75% 100%);
    mask: radial-gradient(transparent 55%, #000 56%);
  }
  
  .pie-center {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    text-align: center;
    
    .pie-total {
      display: block;
      font-size: 20px;
      font-weight: 700;
      color: #fff;
    }
    
    .pie-label {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.pie-legend {
  width: 100%;
  
  .legend-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 10px 0;
    border-bottom: 1px solid rgba(0, 212, 255, 0.1);
    
    &:last-child {
      border-bottom: none;
    }
    
    .legend-color {
      width: 12px;
      height: 12px;
      border-radius: 3px;
    }
    
    .legend-name {
      flex: 1;
      color: rgba(255, 255, 255, 0.7);
      font-size: 13px;
    }
    
    .legend-value {
      color: #fff;
      font-weight: 600;
    }
  }
}

.records-section {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  
  h3 {
    color: #fff;
    font-size: 18px;
  }
  
  .filter-actions {
    display: flex;
    gap: 12px;
  }
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.record-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(0, 212, 255, 0.03);
  border-radius: 12px;
  
  .record-icon {
    width: 44px;
    height: 44px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .el-icon {
      font-size: 20px;
      color: #fff;
    }
    
    &.order {
      background: linear-gradient(135deg, #10b981 0%, #059669 100%);
    }
    
    &.withdraw {
      background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
    }
  }
  
  .record-info {
    flex: 1;
    
    .record-title {
      display: block;
      color: #fff;
      font-size: 14px;
      margin-bottom: 4px;
    }
    
    .record-desc {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
  
  .record-time {
    color: rgba(255, 255, 255, 0.4);
    font-size: 13px;
  }
  
  .record-amount {
    font-size: 18px;
    font-weight: 600;
    
    &.order {
      color: #10b981;
    }
    
    &.withdraw {
      color: #f59e0b;
    }
  }
}

.load-more {
  text-align: center;
  margin-top: 20px;
}

.withdraw-form {
  .available-balance {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px;
    background: rgba(0, 212, 255, 0.1);
    border-radius: 12px;
    margin-bottom: 24px;
    
    .label {
      color: rgba(255, 255, 255, 0.7);
    }
    
    .value {
      font-size: 24px;
      font-weight: 700;
      color: #00d4ff;
    }
  }
  
  .withdraw-amount {
    margin-bottom: 24px;
    
    label {
      display: block;
      color: rgba(255, 255, 255, 0.7);
      margin-bottom: 10px;
    }
    
    .amount-input {
      display: flex;
      align-items: center;
      background: rgba(0, 212, 255, 0.05);
      border: 1px solid rgba(0, 212, 255, 0.2);
      border-radius: 12px;
      padding: 12px 16px;
      
      .currency {
        font-size: 20px;
        color: #00d4ff;
        margin-right: 8px;
      }
      
      input {
        flex: 1;
        background: none;
        border: none;
        outline: none;
        color: #fff;
        font-size: 20px;
      }
      
      .all-btn {
        padding: 6px 12px;
        background: rgba(0, 212, 255, 0.2);
        border: none;
        border-radius: 6px;
        color: #00d4ff;
        cursor: pointer;
        font-size: 12px;
      }
    }
  }
  
  .withdraw-method {
    margin-bottom: 24px;
    
    label {
      display: block;
      color: rgba(255, 255, 255, 0.7);
      margin-bottom: 10px;
    }
    
    .method-options {
      display: flex;
      gap: 12px;
      
      .method-item {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 8px;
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
        
        .method-icon {
          width: 40px;
          height: 40px;
          border-radius: 10px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 10px;
          color: #fff;
          
          &.wechat { background: #07c160; }
          &.alipay { background: #1677ff; }
          &.bank { background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%); }
        }
        
        span:last-child {
          color: rgba(255, 255, 255, 0.8);
          font-size: 13px;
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
      font-size: 12px;
      margin-bottom: 6px;
      
      &:last-child {
        margin-bottom: 0;
      }
    }
  }
}

:deep(.el-input__wrapper), :deep(.el-select__wrapper) {
  background: rgba(0, 212, 255, 0.05);
  border: 1px solid rgba(0, 212, 255, 0.2);
  box-shadow: none;
}

:deep(.el-dialog) {
  background: rgba(19, 26, 53, 0.98);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 20px;
}
</style>
