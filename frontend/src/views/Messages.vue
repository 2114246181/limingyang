<template>
  <div class="messages-page">
    <div class="page-header">
      <h1>消息中心</h1>
      <div class="header-actions">
        <el-button type="primary" plain size="small" @click="markAllRead">
          <el-icon><Check /></el-icon> 全部已读
        </el-button>
      </div>
    </div>

    <div class="messages-container">
      <!-- Message Categories -->
      <div class="message-sidebar">
        <div class="category-list">
          <div class="category-item" :class="{ active: activeCategory === 'all' }" @click="activeCategory = 'all'">
            <el-icon><ChatDotRound /></el-icon>
            <span>全部消息</span>
            <el-badge :value="totalUnread" :hidden="!totalUnread" />
          </div>
          <div class="category-item" :class="{ active: activeCategory === 'system' }" @click="activeCategory = 'system'">
            <el-icon><Bell /></el-icon>
            <span>系统通知</span>
            <el-badge :value="unreadCounts.system" :hidden="!unreadCounts.system" />
          </div>
          <div class="category-item" :class="{ active: activeCategory === 'order' }" @click="activeCategory = 'order'">
            <el-icon><Document /></el-icon>
            <span>订单消息</span>
            <el-badge :value="unreadCounts.order" :hidden="!unreadCounts.order" />
          </div>
          <div class="category-item" :class="{ active: activeCategory === 'wallet' }" @click="activeCategory = 'wallet'">
            <el-icon><Wallet /></el-icon>
            <span>钱包通知</span>
            <el-badge :value="unreadCounts.wallet" :hidden="!unreadCounts.wallet" />
          </div>
          <div class="category-item" :class="{ active: activeCategory === 'promotion' }" @click="activeCategory = 'promotion'">
            <el-icon><Present /></el-icon>
            <span>优惠活动</span>
            <el-badge :value="unreadCounts.promotion" :hidden="!unreadCounts.promotion" />
          </div>
        </div>
      </div>

      <!-- Message List -->
      <div class="message-list">
        <div class="message-item" v-for="(msg, index) in filteredMessages" :key="index" 
             :class="{ unread: !msg.read }" @click="openMessage(msg)">
          <div class="message-icon" :class="msg.type">
            <el-icon v-if="msg.type === 'system'"><Bell /></el-icon>
            <el-icon v-else-if="msg.type === 'order'"><Document /></el-icon>
            <el-icon v-else-if="msg.type === 'wallet'"><Wallet /></el-icon>
            <el-icon v-else><Present /></el-icon>
          </div>
          <div class="message-content">
            <div class="message-header">
              <span class="message-title">{{ msg.title }}</span>
              <span class="message-time">{{ msg.time }}</span>
            </div>
            <p class="message-preview">{{ msg.content }}</p>
          </div>
          <div class="message-actions">
            <el-button type="danger" plain size="small" circle @click.stop="deleteMessage(index)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>

        <div class="empty-state" v-if="filteredMessages.length === 0">
          <el-icon><ChatDotRound /></el-icon>
          <p>暂无消息</p>
        </div>
      </div>
    </div>

    <!-- Message Detail Dialog -->
    <el-dialog v-model="showDetail" :title="currentMessage?.title" width="600px" class="message-dialog">
      <div class="message-detail" v-if="currentMessage">
        <div class="detail-meta">
          <span class="detail-type" :class="currentMessage.type">
            {{ typeLabels[currentMessage.type] }}
          </span>
          <span class="detail-time">{{ currentMessage.time }}</span>
        </div>
        <div class="detail-content">
          {{ currentMessage.content }}
        </div>
        <div class="detail-actions" v-if="currentMessage.actionUrl">
          <el-button type="primary" @click="handleAction">{{ currentMessage.actionText || '查看详情' }}</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Bell, Document, Wallet, Present, Check, Delete } from '@element-plus/icons-vue'

const activeCategory = ref('all')
const showDetail = ref(false)
const currentMessage = ref(null)

const typeLabels = {
  system: '系统通知',
  order: '订单消息',
  wallet: '钱包通知',
  promotion: '优惠活动'
}

const messages = ref([
  { type: 'order', title: '订单已完成', content: '您的车位预约订单已完成，感谢您的使用！请对本次服务进行评价。', time: '10分钟前', read: false },
  { type: 'system', title: '系统维护通知', content: '系统将于今晚22:00-24:00进行维护升级，届时部分功能可能无法使用，请提前做好安排。', time: '1小时前', read: false },
  { type: 'wallet', title: '充值成功', content: '您已成功充值 ¥100.00，当前余额 ¥1,280.50。', time: '2小时前', read: true },
  { type: 'promotion', title: '新用户专享优惠', content: '恭喜您获得新用户专享优惠券一张，首单立减10元，有效期7天。', time: '1天前', read: false },
  { type: 'order', title: '订单即将开始', content: '您预约的车位将于30分钟后开始使用，请准时到达。地址：朝阳区建国路88号。', time: '1天前', read: true },
  { type: 'system', title: '账户安全提醒', content: '检测到您的账户在新设备登录，如非本人操作，请及时修改密码。', time: '2天前', read: true },
  { type: 'wallet', title: '收入到账', content: '您的车位出租收入 ¥25.00 已到账，可在钱包中查看。', time: '3天前', read: true },
  { type: 'promotion', title: '周末特惠活动', content: '本周末预约车位享8折优惠，快来抢购吧！活动时间：12月28日-29日。', time: '5天前', read: true }
])

const unreadCounts = computed(() => {
  const counts = { system: 0, order: 0, wallet: 0, promotion: 0 }
  messages.value.forEach(msg => {
    if (!msg.read) counts[msg.type]++
  })
  return counts
})

const totalUnread = computed(() => messages.value.filter(m => !m.read).length)

const filteredMessages = computed(() => {
  if (activeCategory.value === 'all') return messages.value
  return messages.value.filter(m => m.type === activeCategory.value)
})

const openMessage = (msg) => {
  msg.read = true
  currentMessage.value = msg
  showDetail.value = true
}

const deleteMessage = (index) => {
  messages.value.splice(index, 1)
  ElMessage.success('删除成功')
}

const markAllRead = () => {
  messages.value.forEach(m => m.read = true)
  ElMessage.success('已全部标记为已读')
}

const handleAction = () => {
  showDetail.value = false
}
</script>

<style lang="scss" scoped>
.messages-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  
  h1 {
    font-size: 28px;
    color: #fff;
  }
}

.messages-container {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 24px;
}

.message-sidebar {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 16px;
  height: fit-content;
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  color: rgba(255, 255, 255, 0.7);
  
  .el-icon {
    font-size: 18px;
  }
  
  span {
    flex: 1;
    font-size: 14px;
  }
  
  &:hover {
    background: rgba(0, 212, 255, 0.1);
    color: #fff;
  }
  
  &.active {
    background: rgba(0, 212, 255, 0.15);
    color: #00d4ff;
    
    .el-icon {
      color: #00d4ff;
    }
  }
}

.message-list {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 16px;
}

.message-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    background: rgba(0, 212, 255, 0.05);
  }
  
  &.unread {
    background: rgba(0, 212, 255, 0.08);
    
    .message-title {
      font-weight: 600;
      
      &::before {
        content: '';
        display: inline-block;
        width: 8px;
        height: 8px;
        background: #00d4ff;
        border-radius: 50%;
        margin-right: 8px;
      }
    }
  }
  
  & + .message-item {
    border-top: 1px solid rgba(0, 212, 255, 0.1);
  }
}

.message-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  
  .el-icon {
    font-size: 20px;
    color: #fff;
  }
  
  &.system {
    background: linear-gradient(135deg, #00d4ff 0%, #0099cc 100%);
  }
  
  &.order {
    background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  }
  
  &.wallet {
    background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  }
  
  &.promotion {
    background: linear-gradient(135deg, #ec4899 0%, #be185d 100%);
  }
}

.message-content {
  flex: 1;
  min-width: 0;
  
  .message-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
    
    .message-title {
      color: #fff;
      font-size: 15px;
    }
    
    .message-time {
      color: rgba(255, 255, 255, 0.4);
      font-size: 12px;
    }
  }
  
  .message-preview {
    color: rgba(255, 255, 255, 0.5);
    font-size: 13px;
    line-height: 1.5;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.message-actions {
  opacity: 0;
  transition: opacity 0.3s;
}

.message-item:hover .message-actions {
  opacity: 1;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  
  .el-icon {
    font-size: 48px;
    color: rgba(0, 212, 255, 0.3);
    margin-bottom: 16px;
  }
  
  p {
    color: rgba(255, 255, 255, 0.4);
  }
}

:deep(.el-dialog) {
  background: rgba(19, 26, 53, 0.98);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 20px;
  
  .el-dialog__header {
    border-bottom: 1px solid rgba(0, 212, 255, 0.1);
  }
  
  .el-dialog__title {
    color: #fff;
  }
}

.message-detail {
  .detail-meta {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 20px;
    
    .detail-type {
      padding: 4px 12px;
      border-radius: 20px;
      font-size: 12px;
      
      &.system {
        background: rgba(0, 212, 255, 0.2);
        color: #00d4ff;
      }
      
      &.order {
        background: rgba(16, 185, 129, 0.2);
        color: #10b981;
      }
      
      &.wallet {
        background: rgba(245, 158, 11, 0.2);
        color: #f59e0b;
      }
      
      &.promotion {
        background: rgba(236, 72, 153, 0.2);
        color: #ec4899;
      }
    }
    
    .detail-time {
      color: rgba(255, 255, 255, 0.4);
      font-size: 13px;
    }
  }
  
  .detail-content {
    color: rgba(255, 255, 255, 0.8);
    line-height: 1.8;
    font-size: 15px;
  }
  
  .detail-actions {
    margin-top: 24px;
    text-align: right;
  }
}
</style>
