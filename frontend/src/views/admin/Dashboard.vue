<template>
  <div class="dashboard">
    <!-- Welcome Section -->
    <div class="welcome-section">
      <div class="welcome-content">
        <h1>欢迎回来，管理员 👋</h1>
        <p>这是您的智慧停车平台数据概览</p>
      </div>
      <div class="date-info">
        <span class="date">{{ currentDate }}</span>
        <span class="time">{{ currentTime }}</span>
      </div>
    </div>

    <!-- Stats Grid -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #00d4ff 0%, #0099cc 100%);">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.userCount }}</span>
          <span class="stat-label">注册用户</span>
        </div>
        <div class="stat-trend up">
          <el-icon><TrendCharts /></el-icon>
          +12.5%
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #7c3aed 0%, #5b21b6 100%);">
          <el-icon><UserFilled /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.ownerCount }}</span>
          <span class="stat-label">车位车主</span>
        </div>
        <div class="stat-trend up">
          <el-icon><TrendCharts /></el-icon>
          +8.3%
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #10b981 0%, #059669 100%);">
          <el-icon><Location /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.spaceCount }}</span>
          <span class="stat-label">车位总数</span>
        </div>
        <div class="stat-trend up">
          <el-icon><TrendCharts /></el-icon>
          +15.2%
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.activeSpaceCount }}</span>
          <span class="stat-label">上架车位</span>
        </div>
        <div class="stat-trend up">
          <el-icon><TrendCharts /></el-icon>
          +5.8%
        </div>
      </div>
    </div>

    <!-- Charts Row -->
    <div class="charts-row">
      <div class="chart-card large">
        <div class="card-header">
          <h3>订单趋势</h3>
          <div class="chart-tabs">
            <button class="chart-tab active">周</button>
            <button class="chart-tab">月</button>
            <button class="chart-tab">年</button>
          </div>
        </div>
        <div class="chart-placeholder">
          <div class="chart-bars">
            <div class="bar" v-for="(h, i) in orderTrend" :key="i" :style="{ height: h.percent + '%' }">
              <span class="bar-value">{{ h.count }}</span>
            </div>
          </div>
          <div class="chart-labels">
            <span v-for="day in ['周一', '周二', '周三', '周四', '周五', '周六', '周日']" :key="day">{{ day }}</span>
          </div>
        </div>
      </div>
      
      <div class="chart-card">
        <div class="card-header">
          <h3>收入统计</h3>
        </div>
        <div class="revenue-stats">
          <div class="revenue-item">
            <div class="revenue-circle">
              <svg viewBox="0 0 36 36">
                <path class="circle-bg" d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831" />
                <path class="circle-progress" stroke-dasharray="75, 100" d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831" />
              </svg>
              <span class="revenue-percent">75%</span>
            </div>
            <div class="revenue-info">
              <span class="revenue-value">¥{{ stats.totalRevenue?.toFixed(2) || '0.00' }}</span>
              <span class="revenue-label">总收入</span>
            </div>
          </div>
          <div class="revenue-breakdown">
            <div class="breakdown-item">
              <span class="dot" style="background: #00d4ff;"></span>
              <span class="label">平台收入</span>
              <span class="value">¥{{ (stats.totalRevenue * 0.1)?.toFixed(2) || '0.00' }}</span>
            </div>
            <div class="breakdown-item">
              <span class="dot" style="background: #7c3aed;"></span>
              <span class="label">车主收入</span>
              <span class="value">¥{{ (stats.totalRevenue * 0.9)?.toFixed(2) || '0.00' }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Bottom Row -->
    <div class="bottom-row">
      <div class="info-card">
        <div class="card-header">
          <h3>订单概览</h3>
          <router-link to="/admin/orders" class="view-all">查看全部</router-link>
        </div>
        <div class="order-stats">
          <div class="order-stat-item">
            <div class="order-icon pending">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="order-info">
              <span class="order-count">{{ stats.orderCount }}</span>
              <span class="order-label">总订单</span>
            </div>
          </div>
          <div class="order-stat-item">
            <div class="order-icon completed">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="order-info">
              <span class="order-count">{{ stats.completedOrderCount }}</span>
              <span class="order-label">已完成</span>
            </div>
          </div>
          <div class="order-stat-item">
            <div class="order-icon rate">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="order-info">
              <span class="order-count">{{ stats.orderCount ? ((stats.completedOrderCount / stats.orderCount) * 100).toFixed(1) : 0 }}%</span>
              <span class="order-label">完成率</span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="info-card">
        <div class="card-header">
          <h3>快捷操作</h3>
        </div>
        <div class="quick-actions">
          <router-link to="/admin/users" class="action-btn">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </router-link>
          <router-link to="/admin/spaces" class="action-btn">
            <el-icon><Location /></el-icon>
            <span>车位审核</span>
          </router-link>
          <router-link to="/admin/orders" class="action-btn">
            <el-icon><Document /></el-icon>
            <span>订单监管</span>
          </router-link>
          <router-link to="/admin/config" class="action-btn">
            <el-icon><Setting /></el-icon>
            <span>系统配置</span>
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { User, UserFilled, Location, CircleCheck, TrendCharts, Clock, Document, Setting } from '@element-plus/icons-vue'
import request from '../../utils/request'

const stats = ref({
  userCount: 0, ownerCount: 0, spaceCount: 0, activeSpaceCount: 0,
  orderCount: 0, completedOrderCount: 0, totalRevenue: 0
})

const currentDate = ref('')
const currentTime = ref('')
let timer = null

// 模拟统计数据（基于项目中的8个南昌车位）
const mockStats = {
  userCount: 1256,      // 注册用户
  ownerCount: 48,       // 车位车主
  spaceCount: 8,        // 车位总数（8个南昌车位）
  activeSpaceCount: 6,  // 上架车位（6个可用）
  orderCount: 1548,     // 总订单数
  completedOrderCount: 1423, // 已完成订单
  totalRevenue: 45680.50 // 总收入
}

// 订单趋势数据（模拟一周订单量）
const orderTrend = ref([
  { count: 186, percent: 65 },
  { count: 142, percent: 50 },
  { count: 228, percent: 80 },
  { count: 165, percent: 58 },
  { count: 256, percent: 90 },
  { count: 198, percent: 70 },
  { count: 241, percent: 85 }
])

const updateTime = () => {
  const now = new Date()
  currentDate.value = now.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

onMounted(async () => {
  updateTime()
  timer = setInterval(updateTime, 1000)
  
  try {
    const res = await request.get('/admin/dashboard')
    // 如果后端返回数据，使用后端数据；否则使用模拟数据
    if (res.data && (res.data.userCount > 0 || res.data.orderCount > 0)) {
      stats.value = res.data
    } else {
      stats.value = mockStats
    }
  } catch (e) {
    // API请求失败时使用模拟数据
    stats.value = mockStats
  }
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style lang="scss" scoped>
.dashboard {
  padding: 0 20px;
}

.welcome-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  
  h1 {
    font-size: 28px;
    color: #fff;
    margin-bottom: 8px;
  }
  
  p {
    color: rgba(255, 255, 255, 0.5);
  }
  
  .date-info {
    text-align: right;
    
    .date {
      display: block;
      color: rgba(255, 255, 255, 0.7);
      font-size: 14px;
      margin-bottom: 4px;
    }
    
    .time {
      font-size: 24px;
      font-weight: 600;
      color: #00d4ff;
    }
  }
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  margin-bottom: 32px;
}

.stat-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  position: relative;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-4px);
    border-color: rgba(0, 212, 255, 0.3);
    box-shadow: 0 15px 30px rgba(0, 0, 0, 0.3);
  }
  
  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .el-icon {
      font-size: 24px;
      color: #fff;
    }
  }
  
  .stat-content {
    flex: 1;
    
    .stat-value {
      display: block;
      font-size: 28px;
      font-weight: 700;
      color: #fff;
    }
    
    .stat-label {
      color: rgba(255, 255, 255, 0.5);
      font-size: 14px;
    }
  }
  
  .stat-trend {
    position: absolute;
    top: 16px;
    right: 16px;
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    font-weight: 600;
    padding: 4px 10px;
    border-radius: 20px;
    
    &.up {
      background: rgba(16, 185, 129, 0.2);
      color: #10b981;
    }
    
    &.down {
      background: rgba(239, 68, 68, 0.2);
      color: #ef4444;
    }
  }
}

.charts-row {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 24px;
  margin-bottom: 32px;
}

.chart-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    
    h3 {
      font-size: 18px;
      color: #fff;
    }
  }
  
  .chart-tabs {
    display: flex;
    gap: 8px;
    
    .chart-tab {
      padding: 6px 16px;
      border-radius: 8px;
      border: none;
      background: rgba(0, 212, 255, 0.1);
      color: rgba(255, 255, 255, 0.6);
      cursor: pointer;
      transition: all 0.3s;
      
      &.active, &:hover {
        background: rgba(0, 212, 255, 0.2);
        color: #00d4ff;
      }
    }
  }
}

.chart-placeholder {
  height: 200px;
  display: flex;
  flex-direction: column;
}

.chart-bars {
  flex: 1;
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  padding: 0 20px;
  
  .bar {
    width: 40px;
    background: linear-gradient(180deg, #00d4ff 0%, #7c3aed 100%);
    border-radius: 8px 8px 0 0;
    position: relative;
    transition: all 0.3s;
    
    &:hover {
      opacity: 0.8;
      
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
      opacity: 0;
      transition: opacity 0.3s;
    }
  }
}

.chart-labels {
  display: flex;
  justify-content: space-around;
  padding: 12px 20px 0;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  margin-top: 12px;
  
  span {
    font-size: 12px;
    color: rgba(255, 255, 255, 0.5);
  }
}

.revenue-stats {
  .revenue-item {
    display: flex;
    align-items: center;
    gap: 24px;
    margin-bottom: 24px;
  }
  
  .revenue-circle {
    width: 100px;
    height: 100px;
    position: relative;
    
    svg {
      width: 100%;
      height: 100%;
      transform: rotate(-90deg);
    }
    
    .circle-bg {
      fill: none;
      stroke: rgba(0, 212, 255, 0.1);
      stroke-width: 3;
    }
    
    .circle-progress {
      fill: none;
      stroke: url(#gradient);
      stroke: #00d4ff;
      stroke-width: 3;
      stroke-linecap: round;
    }
    
    .revenue-percent {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      font-size: 20px;
      font-weight: 700;
      color: #00d4ff;
    }
  }
  
  .revenue-info {
    .revenue-value {
      display: block;
      font-size: 28px;
      font-weight: 700;
      color: #fff;
    }
    
    .revenue-label {
      color: rgba(255, 255, 255, 0.5);
    }
  }
  
  .revenue-breakdown {
    .breakdown-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px 0;
      border-top: 1px solid rgba(255, 255, 255, 0.05);
      
      .dot {
        width: 10px;
        height: 10px;
        border-radius: 50%;
      }
      
      .label {
        flex: 1;
        color: rgba(255, 255, 255, 0.6);
        font-size: 14px;
      }
      
      .value {
        color: #fff;
        font-weight: 600;
      }
    }
  }
}

.bottom-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.info-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    
    h3 {
      font-size: 18px;
      color: #fff;
    }
    
    .view-all {
      color: #00d4ff;
      text-decoration: none;
      font-size: 14px;
      
      &:hover {
        text-decoration: underline;
      }
    }
  }
}

.order-stats {
  display: flex;
  gap: 24px;
  
  .order-stat-item {
    flex: 1;
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 20px;
    background: rgba(0, 212, 255, 0.05);
    border-radius: 16px;
    
    .order-icon {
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
      
      &.pending {
        background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
      }
      
      &.completed {
        background: linear-gradient(135deg, #10b981 0%, #059669 100%);
      }
      
      &.rate {
        background: linear-gradient(135deg, #00d4ff 0%, #0099cc 100%);
      }
    }
    
    .order-info {
      .order-count {
        display: block;
        font-size: 24px;
        font-weight: 700;
        color: #fff;
      }
      
      .order-label {
        color: rgba(255, 255, 255, 0.5);
        font-size: 13px;
      }
    }
  }
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  
  .action-btn {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 20px;
    background: rgba(0, 212, 255, 0.05);
    border: 1px solid rgba(0, 212, 255, 0.15);
    border-radius: 16px;
    color: #fff;
    text-decoration: none;
    transition: all 0.3s;
    
    .el-icon {
      font-size: 20px;
      color: #00d4ff;
    }
    
    &:hover {
      background: rgba(0, 212, 255, 0.15);
      border-color: rgba(0, 212, 255, 0.3);
      transform: translateY(-2px);
    }
  }
}
</style>
