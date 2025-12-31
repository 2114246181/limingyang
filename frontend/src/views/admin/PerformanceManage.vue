<template>
  <div class="performance-manage">
    <div class="page-header">
      <h1>履约保障管理</h1>
      <p>查看和管理订单履约证据，处理纠纷</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon total"><el-icon><Document /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.total }}</span>
          <span class="stat-label">总履约记录</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon success"><el-icon><CircleCheck /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.completed }}</span>
          <span class="stat-label">已完成</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon pending"><el-icon><Clock /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.pending }}</span>
          <span class="stat-label">待确认</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon dispute"><el-icon><Warning /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.dispute }}</span>
          <span class="stat-label">纠纷处理中</span>
        </div>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-select v-model="filterStatus" placeholder="履约状态" clearable>
        <el-option label="全部" value="" />
        <el-option label="用户已打卡" value="user_checked" />
        <el-option label="车主已确认" value="owner_confirmed" />
        <el-option label="已完成" value="completed" />
        <el-option label="纠纷中" value="dispute" />
      </el-select>
      <el-date-picker v-model="dateRange" type="daterange" range-separator="至" 
                      start-placeholder="开始日期" end-placeholder="结束日期" />
      <el-input v-model="searchKeyword" placeholder="搜索订单号/用户名" clearable style="width: 220px">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
    </div>

    <!-- 履约记录列表 -->
    <div class="record-list">
      <div class="record-card" v-for="record in records" :key="record.id">
        <div class="record-header">
          <div class="order-info">
            <span class="order-no">订单号: {{ record.orderNo }}</span>
            <el-tag :type="getStatusType(record.status)" size="small">{{ getStatusText(record.status) }}</el-tag>
          </div>
          <span class="record-time">{{ record.createTime }}</span>
        </div>

        <div class="record-body">
          <!-- 订单基本信息 -->
          <div class="info-section">
            <h4>订单信息</h4>
            <div class="info-grid">
              <div class="info-item">
                <span class="label">车位名称</span>
                <span class="value">{{ record.spaceName }}</span>
              </div>
              <div class="info-item">
                <span class="label">预约时间</span>
                <span class="value">{{ record.startTime }} - {{ record.endTime }}</span>
              </div>
              <div class="info-item">
                <span class="label">用户</span>
                <span class="value">{{ record.userName }}</span>
              </div>
              <div class="info-item">
                <span class="label">车主</span>
                <span class="value">{{ record.ownerName }}</span>
              </div>
            </div>
          </div>

          <!-- 用户打卡证据 -->
          <div class="evidence-section" v-if="record.userCheckIn">
            <h4><el-icon><Camera /></el-icon> 用户到达打卡</h4>
            <div class="evidence-content">
              <div class="evidence-images">
                <el-image v-for="(img, idx) in record.userCheckIn.images" :key="idx"
                          :src="img" :preview-src-list="record.userCheckIn.images" fit="cover" />
              </div>
              <div class="evidence-info">
                <p><el-icon><Location /></el-icon> {{ record.userCheckIn.address }}</p>
                <p><el-icon><Clock /></el-icon> {{ record.userCheckIn.time }}</p>
                <p class="coords">坐标: {{ record.userCheckIn.location }}</p>
              </div>
            </div>
          </div>

          <!-- 车主确认 -->
          <div class="confirm-section" v-if="record.ownerConfirm">
            <h4><el-icon><Select /></el-icon> 车主确认</h4>
            <div class="confirm-content">
              <el-tag type="success" v-if="record.ownerConfirm.confirmed">已确认到达</el-tag>
              <el-tag type="danger" v-else>拒绝确认</el-tag>
              <span class="confirm-time">{{ record.ownerConfirm.time }}</span>
              <p class="confirm-remark" v-if="record.ownerConfirm.remark">备注: {{ record.ownerConfirm.remark }}</p>
            </div>
          </div>

          <!-- 离场打卡 -->
          <div class="evidence-section" v-if="record.userCheckOut">
            <h4><el-icon><Camera /></el-icon> 用户离场打卡</h4>
            <div class="evidence-content">
              <div class="evidence-images">
                <el-image v-for="(img, idx) in record.userCheckOut.images" :key="idx"
                          :src="img" :preview-src-list="record.userCheckOut.images" fit="cover" />
              </div>
              <div class="evidence-info">
                <p><el-icon><Clock /></el-icon> {{ record.userCheckOut.time }}</p>
              </div>
            </div>
          </div>
        </div>

        <div class="record-actions">
          <el-button size="small" @click="viewDetail(record)">
            <el-icon><View /></el-icon> 查看详情
          </el-button>
          <el-button size="small" type="warning" v-if="record.status === 'dispute'" @click="handleDispute(record)">
            <el-icon><Edit /></el-icon> 处理纠纷
          </el-button>
          <el-button size="small" type="success" v-if="record.status === 'owner_confirmed'" @click="completeOrder(record)">
            <el-icon><CircleCheck /></el-icon> 确认完成
          </el-button>
        </div>
      </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="showDetailDialog" title="履约详情" width="700px" class="detail-dialog">
      <div class="detail-content" v-if="currentRecord">
        <el-timeline>
          <el-timeline-item timestamp="订单创建" placement="top" type="primary">
            <div class="timeline-content">
              <p>订单号: {{ currentRecord.orderNo }}</p>
              <p>车位: {{ currentRecord.spaceName }}</p>
              <p>金额: ¥{{ currentRecord.amount }}</p>
            </div>
          </el-timeline-item>
          <el-timeline-item v-if="currentRecord.userCheckIn" timestamp="用户到达打卡" placement="top" type="success">
            <div class="timeline-content">
              <p>时间: {{ currentRecord.userCheckIn.time }}</p>
              <p>位置: {{ currentRecord.userCheckIn.address }}</p>
              <div class="timeline-images">
                <el-image v-for="(img, idx) in currentRecord.userCheckIn.images" :key="idx"
                          :src="img" :preview-src-list="currentRecord.userCheckIn.images" fit="cover" />
              </div>
            </div>
          </el-timeline-item>
          <el-timeline-item v-if="currentRecord.ownerConfirm" timestamp="车主确认" placement="top" 
                           :type="currentRecord.ownerConfirm.confirmed ? 'success' : 'danger'">
            <div class="timeline-content">
              <p>状态: {{ currentRecord.ownerConfirm.confirmed ? '已确认' : '拒绝确认' }}</p>
              <p>时间: {{ currentRecord.ownerConfirm.time }}</p>
              <p v-if="currentRecord.ownerConfirm.remark">备注: {{ currentRecord.ownerConfirm.remark }}</p>
            </div>
          </el-timeline-item>
          <el-timeline-item v-if="currentRecord.userCheckOut" timestamp="用户离场" placement="top" type="success">
            <div class="timeline-content">
              <p>时间: {{ currentRecord.userCheckOut.time }}</p>
            </div>
          </el-timeline-item>
          <el-timeline-item v-if="currentRecord.status === 'completed'" timestamp="订单完成" placement="top" type="success">
            <div class="timeline-content">
              <p>交易已完成，费用已结算</p>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-dialog>

    <!-- 纠纷处理弹窗 -->
    <el-dialog v-model="showDisputeDialog" title="处理纠纷" width="500px" class="dispute-dialog">
      <div class="dispute-form">
        <div class="dispute-info">
          <p><strong>订单号:</strong> {{ currentRecord?.orderNo }}</p>
          <p><strong>纠纷原因:</strong> {{ currentRecord?.disputeReason || '用户/车主对履约情况有异议' }}</p>
        </div>
        <el-form-item label="处理结果">
          <el-radio-group v-model="disputeForm.result">
            <el-radio label="user">支持用户</el-radio>
            <el-radio label="owner">支持车主</el-radio>
            <el-radio label="both">双方协商</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理说明">
          <el-input v-model="disputeForm.remark" type="textarea" :rows="3" placeholder="请输入处理说明..." />
        </el-form-item>
        <el-form-item label="退款金额" v-if="disputeForm.result === 'user'">
          <el-input-number v-model="disputeForm.refundAmount" :min="0" :max="currentRecord?.amount" />
        </el-form-item>
      </div>
      <template #footer>
        <el-button @click="showDisputeDialog = false">取消</el-button>
        <el-button type="primary" @click="submitDispute">确认处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, CircleCheck, Clock, Warning, Search, Camera, Location, Select, View, Edit } from '@element-plus/icons-vue'

const filterStatus = ref('')
const dateRange = ref([])
const searchKeyword = ref('')
const showDetailDialog = ref(false)
const showDisputeDialog = ref(false)
const currentRecord = ref(null)

const stats = reactive({ total: 156, completed: 142, pending: 8, dispute: 6 })

const disputeForm = reactive({
  result: 'both',
  remark: '',
  refundAmount: 0
})

// 模拟履约记录数据
const records = ref([
  {
    id: 1,
    orderNo: 'PK20241230001',
    spaceName: '阳光花园地下停车场A区',
    userName: '张三',
    ownerName: '李四',
    startTime: '2024-12-30 09:00',
    endTime: '2024-12-30 12:00',
    amount: 18,
    status: 'completed',
    createTime: '2024-12-30 08:45',
    userCheckIn: {
      images: ['https://images.unsplash.com/photo-1590674899484-d5640e854abe?w=200', 'https://images.unsplash.com/photo-1573348722427-f1d6819fdf98?w=200'],
      address: '阳光花园小区地下一层A区',
      location: '116.405285,39.904989',
      time: '2024-12-30 08:58'
    },
    ownerConfirm: {
      confirmed: true,
      time: '2024-12-30 09:02',
      remark: ''
    },
    userCheckOut: {
      images: ['https://images.unsplash.com/photo-1506521781263-d8422e82f27a?w=200'],
      time: '2024-12-30 11:45'
    }
  },
  {
    id: 2,
    orderNo: 'PK20241230002',
    spaceName: '万达广场停车位B-15',
    userName: '王五',
    ownerName: '赵六',
    startTime: '2024-12-30 14:00',
    endTime: '2024-12-30 18:00',
    amount: 32,
    status: 'owner_confirmed',
    createTime: '2024-12-30 13:30',
    userCheckIn: {
      images: ['https://images.unsplash.com/photo-1470224114660-3f6686c562eb?w=200'],
      address: '万达广场负一层B区',
      location: '116.412285,39.912989',
      time: '2024-12-30 13:55'
    },
    ownerConfirm: {
      confirmed: true,
      time: '2024-12-30 14:00',
      remark: '用户已到达'
    },
    userCheckOut: null
  },
  {
    id: 3,
    orderNo: 'PK20241229003',
    spaceName: '银泰城地下车库C区',
    userName: '小明',
    ownerName: '小红',
    startTime: '2024-12-29 10:00',
    endTime: '2024-12-29 15:00',
    amount: 50,
    status: 'dispute',
    createTime: '2024-12-29 09:45',
    disputeReason: '用户声称车位被占用，无法停车',
    userCheckIn: {
      images: ['https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=200'],
      address: '银泰城购物中心地下二层',
      location: '116.398285,39.898989',
      time: '2024-12-29 10:05'
    },
    ownerConfirm: {
      confirmed: false,
      time: '2024-12-29 10:15',
      remark: '用户停错位置'
    },
    userCheckOut: null
  },
  {
    id: 4,
    orderNo: 'PK20241230004',
    spaceName: '科技园区停车场',
    userName: '测试用户',
    ownerName: '园区物业',
    startTime: '2024-12-30 08:00',
    endTime: '2024-12-30 18:00',
    amount: 70,
    status: 'user_checked',
    createTime: '2024-12-30 07:50',
    userCheckIn: {
      images: ['https://images.unsplash.com/photo-1545179605-1296651e9d43?w=200'],
      address: '高新科技园区2号楼',
      location: '116.385285,39.915989',
      time: '2024-12-30 07:58'
    },
    ownerConfirm: null,
    userCheckOut: null
  }
])

const getStatusType = (status) => {
  const types = { user_checked: 'warning', owner_confirmed: 'primary', completed: 'success', dispute: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { user_checked: '待车主确认', owner_confirmed: '已确认', completed: '已完成', dispute: '纠纷处理中' }
  return texts[status] || status
}

const viewDetail = (record) => {
  currentRecord.value = record
  showDetailDialog.value = true
}

const handleDispute = (record) => {
  currentRecord.value = record
  disputeForm.result = 'both'
  disputeForm.remark = ''
  disputeForm.refundAmount = 0
  showDisputeDialog.value = true
}

const submitDispute = () => {
  ElMessage.success('纠纷处理成功')
  showDisputeDialog.value = false
  // 更新状态
  const record = records.value.find(r => r.id === currentRecord.value.id)
  if (record) record.status = 'completed'
}

const completeOrder = (record) => {
  ElMessageBox.confirm('确认该订单已完成履约？', '提示', { type: 'info' }).then(() => {
    record.status = 'completed'
    ElMessage.success('订单已确认完成')
  })
}

onMounted(() => {})
</script>

<style lang="scss" scoped>
.performance-manage { padding: 0 20px; }

.page-header {
  margin-bottom: 24px;
  h1 { font-size: 24px; color: #fff; margin-bottom: 8px; }
  p { color: rgba(255, 255, 255, 0.5); }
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
  padding: 20px;
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 16px;
  
  .stat-icon {
    width: 48px; height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    .el-icon { font-size: 22px; color: #fff; }
    
    &.total { background: linear-gradient(135deg, #00d4ff 0%, #0099cc 100%); }
    &.success { background: linear-gradient(135deg, #10b981 0%, #059669 100%); }
    &.pending { background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%); }
    &.dispute { background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%); }
  }
  
  .stat-info {
    .stat-value { display: block; font-size: 24px; font-weight: 700; color: #fff; }
    .stat-label { color: rgba(255, 255, 255, 0.5); font-size: 13px; }
  }
}

.filter-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  padding: 20px;
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 16px;
}

.record-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.record-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  overflow: hidden;
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: rgba(0, 212, 255, 0.05);
  border-bottom: 1px solid rgba(0, 212, 255, 0.1);
  
  .order-info {
    display: flex;
    align-items: center;
    gap: 12px;
    .order-no { color: #fff; font-weight: 600; }
  }
  .record-time { color: rgba(255, 255, 255, 0.5); font-size: 13px; }
}

.record-body { padding: 24px; }

.info-section {
  margin-bottom: 24px;
  
  h4 { color: #fff; font-size: 15px; margin-bottom: 16px; }
  
  .info-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
    
    .info-item {
      .label { display: block; color: rgba(255, 255, 255, 0.5); font-size: 12px; margin-bottom: 4px; }
      .value { color: #fff; font-size: 14px; }
    }
  }
}

.evidence-section, .confirm-section {
  margin-bottom: 20px;
  padding: 20px;
  background: rgba(0, 212, 255, 0.05);
  border-radius: 12px;
  
  h4 {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #00d4ff;
    font-size: 14px;
    margin-bottom: 16px;
  }
}

.evidence-content {
  display: flex;
  gap: 20px;
  
  .evidence-images {
    display: flex;
    gap: 10px;
    
    .el-image {
      width: 100px;
      height: 100px;
      border-radius: 8px;
    }
  }
  
  .evidence-info {
    flex: 1;
    
    p {
      display: flex;
      align-items: center;
      gap: 6px;
      color: rgba(255, 255, 255, 0.7);
      font-size: 13px;
      margin-bottom: 8px;
      
      .el-icon { color: #00d4ff; }
    }
    
    .coords { color: rgba(255, 255, 255, 0.4); font-size: 12px; }
  }
}

.confirm-content {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
  
  .confirm-time { color: rgba(255, 255, 255, 0.5); font-size: 13px; }
  .confirm-remark { width: 100%; color: rgba(255, 255, 255, 0.6); font-size: 13px; margin-top: 8px; }
}

.record-actions {
  padding: 16px 24px;
  border-top: 1px solid rgba(0, 212, 255, 0.1);
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

// Dialog styles
:deep(.el-dialog) {
  background: rgba(19, 26, 53, 0.98);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 20px;
  
  .el-dialog__header {
    border-bottom: 1px solid rgba(0, 212, 255, 0.1);
    .el-dialog__title { color: #fff; }
  }
}

.detail-content {
  padding: 20px;
  
  :deep(.el-timeline-item__content) {
    color: #fff;
  }
  
  .timeline-content {
    p { color: rgba(255, 255, 255, 0.7); margin-bottom: 6px; font-size: 13px; }
  }
  
  .timeline-images {
    display: flex;
    gap: 8px;
    margin-top: 10px;
    
    .el-image {
      width: 80px;
      height: 80px;
      border-radius: 8px;
    }
  }
}

.dispute-form {
  .dispute-info {
    padding: 16px;
    background: rgba(239, 68, 68, 0.1);
    border-radius: 10px;
    margin-bottom: 20px;
    
    p { color: rgba(255, 255, 255, 0.8); margin-bottom: 8px; font-size: 14px; }
  }
}
</style>
