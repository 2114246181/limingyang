<template>
  <div class="owner-orders-page">
    <div class="page-header">
      <h1>车位订单</h1>
      <p>管理您车位的预约订单</p>
    </div>

    <!-- Stats Cards -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon today"><el-icon><Calendar /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.today }}</span>
          <span class="stat-label">今日订单</span>
        </div>
        <div class="stat-trend up">+12%</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon pending"><el-icon><Timer /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.pending }}</span>
          <span class="stat-label">待确认</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon ongoing"><el-icon><Van /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.ongoing }}</span>
          <span class="stat-label">进行中</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon income"><el-icon><Wallet /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">¥{{ stats.todayIncome }}</span>
          <span class="stat-label">今日收入</span>
        </div>
        <div class="stat-trend up">+8%</div>
      </div>
    </div>

    <!-- Filter Section -->
    <div class="filter-section">
      <div class="filter-tabs">
        <button v-for="tab in tabs" :key="tab.value" class="tab-btn" :class="{ active: activeTab === tab.value }" @click="activeTab = tab.value">
          {{ tab.label }}
          <span class="badge" v-if="tab.badge">{{ tab.badge }}</span>
        </button>
      </div>
      <div class="filter-actions">
        <el-select v-model="selectedSpace" placeholder="选择车位" style="width: 180px">
          <el-option label="全部车位" value="" />
          <el-option v-for="space in mySpaces" :key="space.id" :label="space.title" :value="space.id" />
        </el-select>
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" />
      </div>
    </div>

    <!-- Orders Table -->
    <div class="orders-table-card">
      <el-table :data="filteredOrders" style="width: 100%" row-class-name="table-row">
        <el-table-column label="订单信息" min-width="280">
          <template #default="{ row }">
            <div class="order-info-cell">
              <img :src="row.userAvatar" alt="user" class="user-avatar" />
              <div class="order-details">
                <span class="order-no">{{ row.orderNo }}</span>
                <span class="user-name">{{ row.userName }} · {{ row.plateNumber }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="车位" min-width="200">
          <template #default="{ row }">
            <div class="space-cell">
              <span class="space-name">{{ row.spaceName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="预约时间" min-width="180">
          <template #default="{ row }">
            <div class="time-cell">
              <span class="date">{{ row.date }}</span>
              <span class="time">{{ row.startTime }} - {{ row.endTime }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="100">
          <template #default="{ row }">
            <span class="amount">¥{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" effect="dark" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <div class="action-btns">
              <el-button v-if="row.status === 0" type="primary" size="small" @click="handleConfirm(row)">确认</el-button>
              <el-button v-if="row.status === 0" size="small" @click="handleReject(row)">拒绝</el-button>
              <el-button v-if="row.status === 1" type="success" size="small" @click="handleComplete(row)">完成</el-button>
              <el-button size="small" plain @click="handleContact(row)">联系</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <span class="total-info">共 {{ filteredOrders.length }} 条订单</span>
        <el-pagination background layout="prev, pager, next" :total="100" :page-size="10" />
      </div>
    </div>

    <!-- Quick Actions Panel -->
    <div class="quick-panel">
      <h3>快捷操作</h3>
      <div class="quick-actions">
        <div class="quick-item" @click="batchConfirm">
          <el-icon><CircleCheck /></el-icon>
          <span>批量确认</span>
        </div>
        <div class="quick-item" @click="exportOrders">
          <el-icon><Download /></el-icon>
          <span>导出订单</span>
        </div>
        <div class="quick-item" @click="viewCalendar">
          <el-icon><Calendar /></el-icon>
          <span>日历视图</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, Timer, Van, Wallet, CircleCheck, Download } from '@element-plus/icons-vue'

const activeTab = ref('all')
const selectedSpace = ref('')
const dateRange = ref([])

const stats = reactive({ today: 8, pending: 3, ongoing: 2, todayIncome: 256 })

const tabs = [
  { label: '全部', value: 'all' },
  { label: '待确认', value: 'pending', badge: 3 },
  { label: '进行中', value: 'ongoing', badge: 2 },
  { label: '已完成', value: 'completed' },
  { label: '已取消', value: 'cancelled' }
]

const mySpaces = [
  { id: 1, title: '朝阳区建国路88号' },
  { id: 2, title: '海淀区中关村科技园' },
  { id: 3, title: '西城区金融街购物中心' }
]

const orders = ref([
  { id: 1, orderNo: 'PK202412300001', userName: '张先生', userAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user1', plateNumber: '京A88888', spaceName: '朝阳区建国路88号', date: '2024-12-30', startTime: '09:00', endTime: '18:00', amount: 72, status: 0 },
  { id: 2, orderNo: 'PK202412300002', userName: '李女士', userAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user2', plateNumber: '京B66666', spaceName: '海淀区中关村科技园', date: '2024-12-30', startTime: '10:00', endTime: '16:00', amount: 60, status: 1 },
  { id: 3, orderNo: 'PK202412290003', userName: '王先生', userAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user3', plateNumber: '京C12345', spaceName: '朝阳区建国路88号', date: '2024-12-29', startTime: '08:00', endTime: '12:00', amount: 32, status: 2 },
  { id: 4, orderNo: 'PK202412290004', userName: '赵女士', userAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user4', plateNumber: '京D99999', spaceName: '西城区金融街购物中心', date: '2024-12-29', startTime: '14:00', endTime: '20:00', amount: 72, status: 0 },
  { id: 5, orderNo: 'PK202412280005', userName: '刘先生', userAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user5', plateNumber: '京E77777', spaceName: '海淀区中关村科技园', date: '2024-12-28', startTime: '09:00', endTime: '17:00', amount: 80, status: 3 }
])

const filteredOrders = computed(() => {
  let result = orders.value
  if (activeTab.value !== 'all') {
    const statusMap = { pending: 0, ongoing: 1, completed: 2, cancelled: 3 }
    result = result.filter(o => o.status === statusMap[activeTab.value])
  }
  if (selectedSpace.value) {
    result = result.filter(o => o.spaceName.includes(selectedSpace.value))
  }
  return result
})

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return types[status]
}

const getStatusText = (status) => {
  const texts = { 0: '待确认', 1: '进行中', 2: '已完成', 3: '已取消' }
  return texts[status]
}

const handleConfirm = (order) => {
  order.status = 1
  ElMessage.success('订单已确认')
}

const handleReject = (order) => {
  ElMessageBox.confirm('确定要拒绝该订单吗？', '提示', { type: 'warning' }).then(() => {
    order.status = 3
    ElMessage.success('订单已拒绝')
  })
}

const handleComplete = (order) => {
  order.status = 2
  ElMessage.success('订单已完成')
}

const handleContact = (order) => {
  ElMessage.info('正在联系用户...')
}

const batchConfirm = () => {
  ElMessage.success('批量确认成功')
}

const exportOrders = () => {
  ElMessage.success('订单导出中...')
}

const viewCalendar = () => {
  ElMessage.info('日历视图开发中')
}
</script>

<style lang="scss" scoped>
.owner-orders-page {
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

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 32px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 16px;
  padding: 20px;
  position: relative;
  
  .stat-icon {
    width: 52px;
    height: 52px;
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .el-icon {
      font-size: 24px;
      color: #fff;
    }
    
    &.today { background: linear-gradient(135deg, #00d4ff 0%, #0099cc 100%); }
    &.pending { background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%); }
    &.ongoing { background: linear-gradient(135deg, #10b981 0%, #059669 100%); }
    &.income { background: linear-gradient(135deg, #7c3aed 0%, #5b21b6 100%); }
  }
  
  .stat-info {
    .stat-value {
      display: block;
      font-size: 24px;
      font-weight: 700;
      color: #fff;
    }
    
    .stat-label {
      font-size: 13px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
  
  .stat-trend {
    position: absolute;
    top: 16px;
    right: 16px;
    padding: 4px 10px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 600;
    
    &.up {
      background: rgba(16, 185, 129, 0.2);
      color: #10b981;
    }
  }
}

.filter-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.filter-tabs {
  display: flex;
  gap: 8px;
  
  .tab-btn {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 10px 20px;
    background: rgba(19, 26, 53, 0.8);
    border: 1px solid rgba(0, 212, 255, 0.15);
    border-radius: 10px;
    color: rgba(255, 255, 255, 0.7);
    cursor: pointer;
    transition: all 0.3s;
    
    .badge {
      background: #ef4444;
      color: #fff;
      padding: 2px 8px;
      border-radius: 10px;
      font-size: 11px;
    }
    
    &:hover, &.active {
      background: rgba(0, 212, 255, 0.15);
      border-color: #00d4ff;
      color: #00d4ff;
    }
  }
}

.filter-actions {
  display: flex;
  gap: 12px;
}

.orders-table-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 24px;
}

.order-info-cell {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .user-avatar {
    width: 40px;
    height: 40px;
    border-radius: 10px;
  }
  
  .order-details {
    .order-no {
      display: block;
      color: #fff;
      font-weight: 600;
      font-size: 14px;
    }
    
    .user-name {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.space-cell {
  .space-name {
    color: rgba(255, 255, 255, 0.8);
    font-size: 14px;
  }
}

.time-cell {
  .date {
    display: block;
    color: #fff;
    font-size: 14px;
  }
  
  .time {
    font-size: 12px;
    color: rgba(255, 255, 255, 0.5);
  }
}

.amount {
  font-size: 16px;
  font-weight: 600;
  color: #00d4ff;
}

.action-btns {
  display: flex;
  gap: 8px;
}

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid rgba(0, 212, 255, 0.1);
  
  .total-info {
    color: rgba(255, 255, 255, 0.5);
    font-size: 14px;
  }
}

.quick-panel {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  
  h3 {
    color: #fff;
    font-size: 16px;
    margin-bottom: 20px;
  }
}

.quick-actions {
  display: flex;
  gap: 16px;
  
  .quick-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 14px 24px;
    background: rgba(0, 212, 255, 0.05);
    border: 1px solid rgba(0, 212, 255, 0.2);
    border-radius: 12px;
    cursor: pointer;
    transition: all 0.3s;
    
    .el-icon {
      font-size: 20px;
      color: #00d4ff;
    }
    
    span {
      color: rgba(255, 255, 255, 0.8);
      font-size: 14px;
    }
    
    &:hover {
      background: rgba(0, 212, 255, 0.1);
      border-color: #00d4ff;
    }
  }
}

:deep(.el-table) {
  background: transparent;
  
  th.el-table__cell {
    background: rgba(0, 212, 255, 0.1);
    color: #00d4ff;
    border-bottom: 1px solid rgba(0, 212, 255, 0.2);
  }
  
  td.el-table__cell {
    background: transparent;
    border-bottom: 1px solid rgba(0, 212, 255, 0.1);
  }
  
  tr:hover td {
    background: rgba(0, 212, 255, 0.05) !important;
  }
}

:deep(.el-input__wrapper), :deep(.el-select__wrapper) {
  background: rgba(0, 212, 255, 0.05);
  border: 1px solid rgba(0, 212, 255, 0.2);
  box-shadow: none;
}
</style>
