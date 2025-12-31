<template>
  <div class="order-manage-page">
    <div class="page-header">
      <h1>订单管理</h1>
      <div class="header-actions">
        <el-button plain @click="handleExport"><el-icon><Download /></el-icon> 导出订单</el-button>
      </div>
    </div>

    <!-- Stats -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #00d4ff 0%, #0099cc 100%)">
          <el-icon><Ticket /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.total }}</span>
          <span class="stat-label">总订单数</span>
        </div>
        <div class="stat-trend up">+12%</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%)">
          <el-icon><Timer /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.pending }}</span>
          <span class="stat-label">待处理</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #10b981 0%, #059669 100%)">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.completed }}</span>
          <span class="stat-label">已完成</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #7c3aed 0%, #5b21b6 100%)">
          <el-icon><Wallet /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">¥{{ stats.revenue }}</span>
          <span class="stat-label">今日收入</span>
        </div>
        <div class="stat-trend up">+8%</div>
      </div>
    </div>

    <!-- Filter -->
    <div class="filter-bar">
      <div class="filter-left">
        <el-input v-model="searchKeyword" placeholder="搜索订单号/用户名" prefix-icon="Search" style="width: 240px" />
        <el-select v-model="statusFilter" placeholder="订单状态" style="width: 140px">
          <el-option label="全部" value="" />
          <el-option label="待支付" :value="0" />
          <el-option label="进行中" :value="1" />
          <el-option label="已完成" :value="2" />
          <el-option label="已取消" :value="3" />
          <el-option label="已退款" :value="4" />
        </el-select>
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" />
      </div>
      <div class="filter-right">
        <el-button plain @click="handleRefresh"><el-icon><Refresh /></el-icon> 刷新</el-button>
      </div>
    </div>

    <!-- Orders Table -->
    <div class="table-card">
      <el-table :data="filteredOrders" style="width: 100%">
        <el-table-column type="selection" width="50" />
        <el-table-column label="订单信息" min-width="260">
          <template #default="{ row }">
            <div class="order-cell">
              <span class="order-no">{{ row.orderNo }}</span>
              <span class="order-time">{{ row.createTime }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="用户" width="160">
          <template #default="{ row }">
            <div class="user-cell">
              <img :src="row.userAvatar" alt="user" />
              <div class="user-info">
                <span class="username">{{ row.userName }}</span>
                <span class="plate">{{ row.plateNumber }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="车位" min-width="200">
          <template #default="{ row }">
            <span class="space-name">{{ row.spaceName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="预约时间" width="180">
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
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.status === 1" type="success" link size="small" @click="handleComplete(row)">完成</el-button>
            <el-button v-if="row.status === 2" type="warning" link size="small" @click="handleRefund(row)">退款</el-button>
            <el-button v-if="row.status === 0" type="danger" link size="small" @click="handleCancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <div class="batch-actions">
          <el-checkbox v-model="selectAll">全选</el-checkbox>
          <el-button size="small" plain :disabled="!hasSelection">批量导出</el-button>
        </div>
        <el-pagination background layout="total, prev, pager, next, jumper" :total="orders.length" :page-size="10" />
      </div>
    </div>

    <!-- Order Detail Dialog -->
    <el-dialog v-model="showDetailDialog" title="订单详情" width="680px">
      <div class="order-detail" v-if="currentOrder">
        <div class="detail-section">
          <h4>订单信息</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="label">订单号</span>
              <span class="value">{{ currentOrder.orderNo }}</span>
            </div>
            <div class="detail-item">
              <span class="label">创建时间</span>
              <span class="value">{{ currentOrder.createTime }}</span>
            </div>
            <div class="detail-item">
              <span class="label">订单状态</span>
              <el-tag :type="getStatusType(currentOrder.status)" effect="dark" size="small">
                {{ getStatusText(currentOrder.status) }}
              </el-tag>
            </div>
            <div class="detail-item">
              <span class="label">订单金额</span>
              <span class="value highlight">¥{{ currentOrder.amount }}</span>
            </div>
          </div>
        </div>
        <div class="detail-section">
          <h4>用户信息</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="label">用户名</span>
              <span class="value">{{ currentOrder.userName }}</span>
            </div>
            <div class="detail-item">
              <span class="label">车牌号</span>
              <span class="value">{{ currentOrder.plateNumber }}</span>
            </div>
          </div>
        </div>
        <div class="detail-section">
          <h4>车位信息</h4>
          <div class="detail-grid">
            <div class="detail-item full">
              <span class="label">车位名称</span>
              <span class="value">{{ currentOrder.spaceName }}</span>
            </div>
            <div class="detail-item">
              <span class="label">预约日期</span>
              <span class="value">{{ currentOrder.date }}</span>
            </div>
            <div class="detail-item">
              <span class="label">预约时段</span>
              <span class="value">{{ currentOrder.startTime }} - {{ currentOrder.endTime }}</span>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button v-if="currentOrder?.status === 1" type="success" @click="handleComplete(currentOrder)">完成订单</el-button>
        <el-button v-if="currentOrder?.status === 2" type="warning" @click="handleRefund(currentOrder)">申请退款</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Ticket, Timer, CircleCheck, Wallet, Refresh } from '@element-plus/icons-vue'

const searchKeyword = ref('')
const statusFilter = ref('')
const dateRange = ref([])
const selectAll = ref(false)
const hasSelection = ref(false)
const showDetailDialog = ref(false)
const currentOrder = ref(null)

const stats = reactive({ total: 1856, pending: 23, completed: 1680, revenue: 12580 })

const orders = ref([
  { id: 1, orderNo: 'PK202412300001', userName: '张先生', userAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user1', plateNumber: '京A88888', spaceName: '朝阳区建国路88号地下停车场', date: '2024-12-30', startTime: '09:00', endTime: '18:00', amount: 72, status: 1, createTime: '2024-12-29 20:30' },
  { id: 2, orderNo: 'PK202412300002', userName: '李女士', userAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user2', plateNumber: '京B66666', spaceName: '海淀区中关村科技园停车场', date: '2024-12-30', startTime: '10:00', endTime: '16:00', amount: 60, status: 0, createTime: '2024-12-30 08:15' },
  { id: 3, orderNo: 'PK202412290003', userName: '王先生', userAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user3', plateNumber: '京C12345', spaceName: '西城区金融街购物中心停车场', date: '2024-12-29', startTime: '08:00', endTime: '12:00', amount: 48, status: 2, createTime: '2024-12-28 22:00' },
  { id: 4, orderNo: 'PK202412290004', userName: '赵女士', userAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user4', plateNumber: '京D99999', spaceName: '东城区王府井百货停车场', date: '2024-12-29', startTime: '14:00', endTime: '20:00', amount: 90, status: 3, createTime: '2024-12-28 18:30' },
  { id: 5, orderNo: 'PK202412280005', userName: '刘先生', userAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user5', plateNumber: '京E77777', spaceName: '丰台区万达广场停车场', date: '2024-12-28', startTime: '09:00', endTime: '17:00', amount: 48, status: 4, createTime: '2024-12-27 21:00' }
])

const filteredOrders = computed(() => {
  let result = orders.value
  if (searchKeyword.value) {
    result = result.filter(o => o.orderNo.includes(searchKeyword.value) || o.userName.includes(searchKeyword.value))
  }
  if (statusFilter.value !== '') {
    result = result.filter(o => o.status === statusFilter.value)
  }
  return result
})

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info', 4: 'danger' }
  return types[status]
}

const getStatusText = (status) => {
  const texts = { 0: '待支付', 1: '进行中', 2: '已完成', 3: '已取消', 4: '已退款' }
  return texts[status]
}

const handleExport = () => {
  ElMessage.success('订单导出中...')
}

const handleRefresh = () => {
  ElMessage.success('刷新成功')
}

const handleDetail = (order) => {
  currentOrder.value = order
  showDetailDialog.value = true
}

const handleComplete = (order) => {
  order.status = 2
  ElMessage.success('订单已完成')
  showDetailDialog.value = false
}

const handleRefund = (order) => {
  ElMessageBox.confirm('确定要为该订单申请退款吗？', '提示', { type: 'warning' }).then(() => {
    order.status = 4
    ElMessage.success('退款申请已提交')
    showDetailDialog.value = false
  })
}

const handleCancel = (order) => {
  ElMessageBox.confirm('确定要取消该订单吗？', '提示', { type: 'warning' }).then(() => {
    order.status = 3
    ElMessage.success('订单已取消')
  })
}
</script>

<style lang="scss" scoped>
.order-manage-page {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  
  h1 {
    font-size: 24px;
    color: #fff;
  }
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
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
  }
  
  .stat-info {
    .stat-value {
      display: block;
      font-size: 28px;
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

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  
  .filter-left {
    display: flex;
    gap: 12px;
  }
}

.table-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 20px;
}

.order-cell {
  .order-no {
    display: block;
    color: #fff;
    font-weight: 600;
    margin-bottom: 4px;
  }
  
  .order-time {
    font-size: 12px;
    color: rgba(255, 255, 255, 0.5);
  }
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  
  img {
    width: 36px;
    height: 36px;
    border-radius: 8px;
  }
  
  .user-info {
    .username {
      display: block;
      color: #fff;
      font-size: 14px;
    }
    
    .plate {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.space-name {
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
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

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid rgba(0, 212, 255, 0.1);
  
  .batch-actions {
    display: flex;
    align-items: center;
    gap: 16px;
  }
}

.order-detail {
  .detail-section {
    margin-bottom: 24px;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    h4 {
      color: #00d4ff;
      font-size: 14px;
      margin-bottom: 16px;
      padding-bottom: 8px;
      border-bottom: 1px solid rgba(0, 212, 255, 0.2);
    }
  }
  
  .detail-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    
    .detail-item {
      &.full {
        grid-column: span 2;
      }
      
      .label {
        display: block;
        font-size: 12px;
        color: rgba(255, 255, 255, 0.5);
        margin-bottom: 6px;
      }
      
      .value {
        color: #fff;
        font-size: 14px;
        
        &.highlight {
          color: #00d4ff;
          font-size: 18px;
          font-weight: 600;
        }
      }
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

:deep(.el-dialog) {
  background: rgba(19, 26, 53, 0.98);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 20px;
}
</style>
