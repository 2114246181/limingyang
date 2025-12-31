<template>
  <div class="my-orders-page">
    <div class="page-header">
      <h1>我的订单</h1>
      <p>查看和管理您的车位预约订单</p>
    </div>

    <!-- Order Stats -->
    <div class="order-stats">
      <div class="stat-card" v-for="(stat, index) in orderStats" :key="index">
        <div class="stat-icon" :style="{ background: stat.gradient }">
          <el-icon><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stat.value }}</span>
          <span class="stat-label">{{ stat.label }}</span>
        </div>
      </div>
    </div>

    <!-- Filter Tabs -->
    <div class="filter-section">
      <div class="filter-tabs">
        <button v-for="tab in tabs" :key="tab.value" class="tab-btn" :class="{ active: activeTab === tab.value }" @click="activeTab = tab.value">
          {{ tab.label }}
          <span class="count" v-if="tab.count">{{ tab.count }}</span>
        </button>
      </div>
      <div class="filter-actions">
        <el-input v-model="searchKeyword" placeholder="搜索订单" prefix-icon="Search" style="width: 200px" />
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" />
      </div>
    </div>

    <!-- Order List -->
    <div class="order-list">
      <div class="order-card" v-for="order in filteredOrders" :key="order.id">
        <div class="order-header">
          <div class="order-info">
            <span class="order-no">订单号: {{ order.orderNo }}</span>
            <span class="order-time">{{ order.createTime }}</span>
          </div>
          <el-tag :type="getStatusType(order.status)" effect="dark">{{ getStatusText(order.status) }}</el-tag>
        </div>

        <div class="order-content">
          <div class="space-image">
            <img :src="order.spaceImage || 'https://picsum.photos/200/150?random=' + order.id" alt="space" />
          </div>
          <div class="space-info">
            <h3>{{ order.spaceName }}</h3>
            <p class="address"><el-icon><Location /></el-icon> {{ order.address }}</p>
            <div class="time-info">
              <span><el-icon><Clock /></el-icon> {{ order.startTime }} - {{ order.endTime }}</span>
              <span class="duration">共 {{ order.duration }} 小时</span>
            </div>
            <p class="plate"><el-icon><Van /></el-icon> {{ order.plateNumber }}</p>
          </div>
          <div class="order-price">
            <span class="price-label">订单金额</span>
            <span class="price-value">¥{{ order.amount }}</span>
          </div>
        </div>

        <div class="order-footer">
          <div class="owner-info">
            <img :src="order.ownerAvatar" alt="owner" />
            <span>{{ order.ownerName }}</span>
          </div>
          <div class="order-actions">
            <el-button v-if="order.status === 0" type="primary" @click="handlePay(order)">立即支付</el-button>
            <el-button v-if="order.status === 0" @click="handleCancel(order)">取消订单</el-button>
            <el-button v-if="order.status === 1" type="primary" plain @click="handleNavigate(order)">导航前往</el-button>
            <el-button v-if="order.status === 1" type="success" @click="handleCheckIn(order)">履约打卡</el-button>
            <el-button v-if="order.status === 2" type="primary" @click="handleReview(order)">评价订单</el-button>
            <el-button v-if="order.status === 2" plain @click="handleRebook(order)">再次预约</el-button>
            <el-button plain @click="handleDetail(order)">查看详情</el-button>
          </div>
        </div>
      </div>

      <div class="empty-state" v-if="filteredOrders.length === 0">
        <el-icon><Document /></el-icon>
        <p>暂无订单</p>
        <el-button type="primary" @click="$router.push('/')">去预约车位</el-button>
      </div>
    </div>

    <!-- Pagination -->
    <div class="pagination-wrapper" v-if="totalFilteredOrders > 0">
      <el-pagination background layout="prev, pager, next, total" 
                     :total="totalFilteredOrders" 
                     :page-size="pageSize" 
                     v-model:current-page="currentPage" />
    </div>

    <!-- Review Dialog -->
    <el-dialog v-model="showReviewDialog" title="评价订单" width="500px">
      <div class="review-form">
        <div class="rating-section">
          <span class="rating-label">服务评分</span>
          <el-rate v-model="reviewForm.rating" :colors="['#f59e0b', '#f59e0b', '#f59e0b']" />
        </div>
        <el-input v-model="reviewForm.content" type="textarea" :rows="4" placeholder="分享您的使用体验..." />
        <div class="review-tags">
          <span v-for="tag in reviewTags" :key="tag" class="review-tag" :class="{ active: reviewForm.tags.includes(tag) }" @click="toggleTag(tag)">
            {{ tag }}
          </span>
        </div>
      </div>
      <template #footer>
        <el-button @click="showReviewDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Clock, Location, Van, Ticket, CircleCheck, Timer, CircleClose } from '@element-plus/icons-vue'

const router = useRouter()
const activeTab = ref('all')
const searchKeyword = ref('')
const dateRange = ref([])
const showReviewDialog = ref(false)
const currentPage = ref(1)
const pageSize = 5

// 8个南昌市模拟车位点
const mockSpaces = [
  { id: 1001, name: '红谷滩万达广场停车场', address: '南昌市红谷滩区红谷中大道1568号', owner: '王先生' },
  { id: 1002, name: '八一广场地下停车场', address: '南昌市东湖区八一大道376号', owner: '李女士' },
  { id: 1003, name: '绿地中央广场停车位', address: '南昌市红谷滩区绿地中央广场B1层', owner: '张先生' },
  { id: 1004, name: '南昌西站停车场', address: '南昌市红谷滩区西站大街999号', owner: '赵女士' },
  { id: 1005, name: '秋水广场地下车库', address: '南昌市红谷滩区赣江中大道', owner: '陈先生' },
  { id: 1006, name: '滕王阁景区停车场', address: '南昌市东湖区仿古街58号', owner: '刘女士' },
  { id: 1007, name: '南昌大学前湖校区停车场', address: '南昌市红谷滩区学府大道999号', owner: '周先生' },
  { id: 1008, name: '铜锣湾广场停车位', address: '南昌市西湖区中山路380号', owner: '吴女士' }
]

// 生成模拟订单数据（基于8个车位生成多条订单）
const generateOrders = () => {
  const orders = []
  const statuses = [0, 1, 2, 3] // 待支付、进行中、已完成、已取消
  const plates = ['赣A88888', '赣A66666', '赣A12345', '赣A99999']
  
  let orderId = 1
  // 为每个车位生成2-3条订单
  mockSpaces.forEach((space, spaceIndex) => {
    const orderCount = 2 + Math.floor(Math.random() * 2) // 2-3条
    for (let i = 0; i < orderCount; i++) {
      const dayOffset = orderId * -1
      const date = new Date()
      date.setDate(date.getDate() + dayOffset)
      const dateStr = date.toISOString().split('T')[0]
      
      const startHour = 8 + Math.floor(Math.random() * 6)
      const duration = 2 + Math.floor(Math.random() * 8)
      const endHour = startHour + duration
      const pricePerHour = 6 + Math.floor(Math.random() * 6)
      
      orders.push({
        id: orderId,
        spaceId: space.id,
        orderNo: `PK${dateStr.replace(/-/g, '')}${String(orderId).padStart(4, '0')}`,
        status: statuses[orderId % 4],
        spaceName: space.name,
        address: space.address,
        startTime: `${dateStr} ${String(startHour).padStart(2, '0')}:00`,
        endTime: `${dateStr} ${String(endHour).padStart(2, '0')}:00`,
        duration: duration,
        plateNumber: plates[orderId % 4],
        amount: duration * pricePerHour,
        createTime: `${dateStr} ${String(startHour - 1).padStart(2, '0')}:30`,
        ownerName: space.owner,
        ownerAvatar: `https://api.dicebear.com/7.x/avataaars/svg?seed=owner${spaceIndex + 1}`
      })
      orderId++
    }
  })
  
  return orders.sort((a, b) => b.id - a.id) // 按ID倒序
}

const orders = ref(generateOrders())

const orderStats = computed(() => [
  { icon: Ticket, label: '全部订单', value: orders.value.length, gradient: 'linear-gradient(135deg, #00d4ff 0%, #0099cc 100%)' },
  { icon: Timer, label: '待支付', value: orders.value.filter(o => o.status === 0).length, gradient: 'linear-gradient(135deg, #f59e0b 0%, #d97706 100%)' },
  { icon: CircleCheck, label: '已完成', value: orders.value.filter(o => o.status === 2).length, gradient: 'linear-gradient(135deg, #10b981 0%, #059669 100%)' },
  { icon: CircleClose, label: '已取消', value: orders.value.filter(o => o.status === 3).length, gradient: 'linear-gradient(135deg, #ef4444 0%, #dc2626 100%)' }
])

const tabs = computed(() => [
  { label: '全部', value: 'all' },
  { label: '待支付', value: 'pending', count: orders.value.filter(o => o.status === 0).length },
  { label: '进行中', value: 'ongoing', count: orders.value.filter(o => o.status === 1).length },
  { label: '已完成', value: 'completed' },
  { label: '已取消', value: 'cancelled' }
])

const reviewForm = reactive({ rating: 5, content: '', tags: [] })
const reviewTags = ['位置好找', '停车方便', '价格实惠', '环境整洁', '服务周到']

// 筛选后的所有订单（未分页）
const allFilteredOrders = computed(() => {
  let result = orders.value
  if (activeTab.value !== 'all') {
    const statusMap = { pending: 0, ongoing: 1, completed: 2, cancelled: 3 }
    result = result.filter(o => o.status === statusMap[activeTab.value])
  }
  if (searchKeyword.value) {
    result = result.filter(o => o.orderNo.includes(searchKeyword.value) || o.spaceName.includes(searchKeyword.value))
  }
  return result
})

// 总条数
const totalFilteredOrders = computed(() => allFilteredOrders.value.length)

// 当前页显示的订单（分页后）
const filteredOrders = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  const end = start + pageSize
  return allFilteredOrders.value.slice(start, end)
})

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return types[status]
}

const getStatusText = (status) => {
  const texts = { 0: '待支付', 1: '进行中', 2: '已完成', 3: '已取消' }
  return texts[status]
}

const handlePay = (order) => {
  router.push({
    path: '/payment',
    query: {
      orderId: order.id,
      orderNo: order.orderNo,
      spaceName: order.spaceName,
      address: order.address,
      startTime: order.startTime,
      endTime: order.endTime,
      amount: order.amount
    }
  })
}

const handleCancel = (order) => {
  ElMessageBox.confirm('确定要取消该订单吗？', '提示', { type: 'warning' }).then(() => {
    order.status = 3
    ElMessage.success('订单已取消')
  })
}

const handleNavigate = (order) => {
  ElMessage.info('正在打开导航...')
}

const handleCheckIn = (order) => {
  router.push({
    path: '/checkin',
    query: {
      orderId: order.id,
      orderNo: order.orderNo,
      spaceName: order.spaceName,
      address: order.address,
      startTime: order.startTime,
      endTime: order.endTime
    }
  })
}

const handleReview = (order) => {
  showReviewDialog.value = true
}

const handleRebook = (order) => {
  router.push(`/space/${order.spaceId}`)
}

const handleDetail = (order) => {
  ElMessage.info('查看订单详情')
}

const toggleTag = (tag) => {
  const index = reviewForm.tags.indexOf(tag)
  if (index > -1) {
    reviewForm.tags.splice(index, 1)
  } else {
    reviewForm.tags.push(tag)
  }
}

const submitReview = () => {
  ElMessage.success('评价提交成功')
  showReviewDialog.value = false
}
</script>

<style lang="scss" scoped>
.my-orders-page {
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

.order-stats {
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
    
    .count {
      background: rgba(0, 212, 255, 0.2);
      padding: 2px 8px;
      border-radius: 10px;
      font-size: 12px;
      color: #00d4ff;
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

.order-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  overflow: hidden;
  transition: all 0.3s;
  
  &:hover {
    border-color: rgba(0, 212, 255, 0.3);
    box-shadow: 0 10px 40px rgba(0, 212, 255, 0.1);
  }
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: rgba(0, 212, 255, 0.05);
  border-bottom: 1px solid rgba(0, 212, 255, 0.1);
  
  .order-info {
    display: flex;
    gap: 20px;
    
    .order-no {
      color: #fff;
      font-weight: 600;
    }
    
    .order-time {
      color: rgba(255, 255, 255, 0.5);
      font-size: 13px;
    }
  }
}

.order-content {
  display: flex;
  gap: 24px;
  padding: 24px;
  
  .space-image {
    width: 180px;
    height: 120px;
    border-radius: 12px;
    overflow: hidden;
    flex-shrink: 0;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }
  
  .space-info {
    flex: 1;
    
    h3 {
      font-size: 18px;
      color: #fff;
      margin-bottom: 12px;
    }
    
    p, .time-info {
      display: flex;
      align-items: center;
      gap: 8px;
      color: rgba(255, 255, 255, 0.6);
      font-size: 14px;
      margin-bottom: 8px;
      
      .el-icon {
        color: #00d4ff;
      }
      
      .duration {
        margin-left: 16px;
        color: #00d4ff;
      }
    }
  }
  
  .order-price {
    text-align: right;
    
    .price-label {
      display: block;
      font-size: 13px;
      color: rgba(255, 255, 255, 0.5);
      margin-bottom: 8px;
    }
    
    .price-value {
      font-size: 28px;
      font-weight: 700;
      background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  border-top: 1px solid rgba(0, 212, 255, 0.1);
  
  .owner-info {
    display: flex;
    align-items: center;
    gap: 10px;
    
    img {
      width: 32px;
      height: 32px;
      border-radius: 8px;
    }
    
    span {
      color: rgba(255, 255, 255, 0.7);
      font-size: 14px;
    }
  }
  
  .order-actions {
    display: flex;
    gap: 10px;
  }
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  
  .el-icon {
    font-size: 64px;
    color: rgba(0, 212, 255, 0.3);
    margin-bottom: 16px;
  }
  
  p {
    color: rgba(255, 255, 255, 0.5);
    margin-bottom: 24px;
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

.review-form {
  .rating-section {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 20px;
    
    .rating-label {
      color: rgba(255, 255, 255, 0.7);
    }
  }
  
  .review-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    margin-top: 16px;
    
    .review-tag {
      padding: 6px 14px;
      background: rgba(0, 212, 255, 0.1);
      border: 1px solid rgba(0, 212, 255, 0.2);
      border-radius: 20px;
      color: rgba(255, 255, 255, 0.7);
      font-size: 13px;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover, &.active {
        background: rgba(0, 212, 255, 0.2);
        border-color: #00d4ff;
        color: #00d4ff;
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
