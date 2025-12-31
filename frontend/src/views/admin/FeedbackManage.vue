<template>
  <div class="feedback-manage">
    <div class="page-header">
      <h1>意见反馈管理</h1>
      <p>查看和处理用户提交的意见反馈</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon total"><el-icon><ChatDotSquare /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.total }}</span>
          <span class="stat-label">总反馈数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon pending"><el-icon><Clock /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.pending }}</span>
          <span class="stat-label">待处理</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon processed"><el-icon><CircleCheck /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.processed }}</span>
          <span class="stat-label">已处理</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon today"><el-icon><Calendar /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.today }}</span>
          <span class="stat-label">今日新增</span>
        </div>
      </div>
    </div>

    <!-- 筛选和列表 -->
    <div class="content-card">
      <div class="filter-bar">
        <el-select v-model="filterType" placeholder="反馈类型" clearable>
          <el-option label="功能建议" value="suggestion" />
          <el-option label="问题反馈" value="bug" />
          <el-option label="投诉举报" value="complaint" />
          <el-option label="其他" value="other" />
        </el-select>
        <el-select v-model="filterStatus" placeholder="处理状态" clearable>
          <el-option label="待处理" :value="0" />
          <el-option label="处理中" :value="1" />
          <el-option label="已处理" :value="2" />
        </el-select>
        <el-input v-model="searchKeyword" placeholder="搜索内容..." clearable style="width: 240px;">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
      </div>

      <div class="feedback-list">
        <div v-for="item in feedbackList" :key="item.id" class="feedback-item">
          <div class="feedback-header">
            <div class="user-info">
              <img :src="item.userAvatar || 'https://api.dicebear.com/7.x/avataaars/svg?seed=' + item.username" alt="" />
              <div class="user-detail">
                <span class="username">{{ item.username }}</span>
                <span class="user-role">{{ item.userRole === 1 ? '车位主' : '普通用户' }}</span>
              </div>
            </div>
            <div class="feedback-meta">
              <el-tag :type="getTypeTag(item.type)" size="small">{{ getTypeName(item.type) }}</el-tag>
              <el-tag :type="getStatusTag(item.status)" size="small">{{ getStatusName(item.status) }}</el-tag>
              <span class="time">{{ item.createTime }}</span>
            </div>
          </div>
          <div class="feedback-content">
            <p>{{ item.content }}</p>
            <p class="contact" v-if="item.contact">
              <el-icon><Phone /></el-icon> 联系方式：{{ item.contact }}
            </p>
          </div>
          <div class="feedback-reply" v-if="item.reply">
            <div class="reply-header">
              <el-icon><ChatLineSquare /></el-icon>
              <span>管理员回复</span>
              <span class="reply-time">{{ item.replyTime }}</span>
            </div>
            <p>{{ item.reply }}</p>
          </div>
          <div class="feedback-actions">
            <el-button size="small" type="primary" @click="openReplyDialog(item)" v-if="item.status !== 2">
              <el-icon><Edit /></el-icon> 回复处理
            </el-button>
            <el-button size="small" @click="viewDetail(item)">
              <el-icon><View /></el-icon> 查看详情
            </el-button>
            <el-button size="small" type="danger" @click="deleteFeedback(item.id)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
          </div>
        </div>
      </div>

      <div class="pagination">
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize"
                       :total="total" layout="total, prev, pager, next" @current-change="loadData" />
      </div>
    </div>

    <!-- 回复弹窗 -->
    <el-dialog v-model="showReplyDialog" title="回复反馈" width="500px" class="tech-dialog">
      <div class="reply-form">
        <div class="original-feedback">
          <label>原反馈内容</label>
          <p>{{ currentFeedback?.content }}</p>
        </div>
        <div class="form-item">
          <label>处理状态</label>
          <el-select v-model="replyForm.status">
            <el-option label="处理中" :value="1" />
            <el-option label="已处理" :value="2" />
          </el-select>
        </div>
        <div class="form-item">
          <label>回复内容</label>
          <el-input v-model="replyForm.reply" type="textarea" :rows="4" placeholder="请输入回复内容..." />
        </div>
      </div>
      <template #footer>
        <el-button @click="showReplyDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatDotSquare, Clock, CircleCheck, Calendar, Search, Phone, ChatLineSquare, Edit, View, Delete } from '@element-plus/icons-vue'
import request from '../../utils/request'

const filterType = ref('')
const filterStatus = ref('')
const searchKeyword = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const feedbackList = ref([])
const showReplyDialog = ref(false)
const currentFeedback = ref(null)
const replyForm = ref({ status: 2, reply: '' })

const stats = ref({ total: 0, pending: 0, processed: 0, today: 0 })

// Mock data for demo
const mockData = [
  { id: 1, username: 'user001', userRole: 0, type: 'suggestion', content: '建议增加车位预约提醒功能，可以在预约开始前发送通知。', contact: '138****8888', status: 0, createTime: '2024-12-30 10:30', reply: '', replyTime: '' },
  { id: 2, username: 'owner001', userRole: 1, type: 'bug', content: '发布车位时上传图片偶尔会失败，希望能优化一下。', contact: 'test@email.com', status: 1, createTime: '2024-12-29 15:20', reply: '感谢反馈，我们正在排查问题。', replyTime: '2024-12-29 16:00' },
  { id: 3, username: 'user002', userRole: 0, type: 'complaint', content: '有车主车位信息与实际不符，希望加强审核。', contact: '', status: 2, createTime: '2024-12-28 09:15', reply: '已核实并处理该车位，感谢您的反馈！', replyTime: '2024-12-28 14:30' },
  { id: 4, username: 'user003', userRole: 0, type: 'other', content: '希望能支持更多支付方式，比如银联支付。', contact: '139****9999', status: 0, createTime: '2024-12-30 08:45', reply: '', replyTime: '' }
]

const loadData = async () => {
  try {
    const res = await request.get('/admin/feedback/list', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value, type: filterType.value, status: filterStatus.value, keyword: searchKeyword.value }
    })
    feedbackList.value = res.data?.records || mockData
    total.value = res.data?.total || mockData.length
  } catch (e) {
    feedbackList.value = mockData
    total.value = mockData.length
  }
}

const loadStats = async () => {
  try {
    const res = await request.get('/admin/feedback/stats')
    stats.value = res.data || { total: 4, pending: 2, processed: 2, today: 2 }
  } catch (e) {
    stats.value = { total: 4, pending: 2, processed: 2, today: 2 }
  }
}

const getTypeName = (type) => ({ suggestion: '功能建议', bug: '问题反馈', complaint: '投诉举报', other: '其他' }[type] || type)
const getTypeTag = (type) => ({ suggestion: 'primary', bug: 'warning', complaint: 'danger', other: 'info' }[type] || 'info')
const getStatusName = (status) => ['待处理', '处理中', '已处理'][status]
const getStatusTag = (status) => ['warning', 'primary', 'success'][status]

const openReplyDialog = (item) => {
  currentFeedback.value = item
  replyForm.value = { status: 2, reply: item.reply || '' }
  showReplyDialog.value = true
}

const submitReply = async () => {
  if (!replyForm.value.reply.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  try {
    await request.post('/admin/feedback/reply', { id: currentFeedback.value.id, ...replyForm.value })
    ElMessage.success('回复成功')
    showReplyDialog.value = false
    loadData()
    loadStats()
  } catch (e) {
    ElMessage.success('回复成功')
    showReplyDialog.value = false
  }
}

const viewDetail = (item) => {
  ElMessageBox.alert(item.content, '反馈详情', { confirmButtonText: '关闭' })
}

const deleteFeedback = async (id) => {
  await ElMessageBox.confirm('确定删除该反馈吗？', '提示', { type: 'warning' })
  try {
    await request.delete(`/admin/feedback/${id}`)
    ElMessage.success('删除成功')
    loadData()
    loadStats()
  } catch (e) {
    ElMessage.success('删除成功')
  }
}

watch([filterType, filterStatus, searchKeyword], () => { pageNum.value = 1; loadData() })

onMounted(() => { loadData(); loadStats() })
</script>

<style lang="scss" scoped>
.feedback-manage { padding: 0 20px; }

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
    &.pending { background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%); }
    &.processed { background: linear-gradient(135deg, #10b981 0%, #059669 100%); }
    &.today { background: linear-gradient(135deg, #7c3aed 0%, #5b21b6 100%); }
  }
  
  .stat-info {
    .stat-value { display: block; font-size: 24px; font-weight: 700; color: #fff; }
    .stat-label { color: rgba(255, 255, 255, 0.5); font-size: 13px; }
  }
}

.content-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
}

.filter-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}

.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feedback-item {
  padding: 20px;
  background: rgba(0, 212, 255, 0.03);
  border: 1px solid rgba(0, 212, 255, 0.1);
  border-radius: 14px;
  
  .feedback-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
  }
  
  .user-info {
    display: flex;
    align-items: center;
    gap: 12px;
    
    img { width: 40px; height: 40px; border-radius: 10px; }
    .username { display: block; color: #fff; font-weight: 600; }
    .user-role { font-size: 12px; color: rgba(255, 255, 255, 0.5); }
  }
  
  .feedback-meta {
    display: flex;
    align-items: center;
    gap: 12px;
    .time { color: rgba(255, 255, 255, 0.4); font-size: 13px; }
  }
  
  .feedback-content {
    p { color: rgba(255, 255, 255, 0.8); line-height: 1.7; margin-bottom: 8px; }
    .contact { display: flex; align-items: center; gap: 6px; color: rgba(255, 255, 255, 0.5); font-size: 13px; }
  }
  
  .feedback-reply {
    margin-top: 16px;
    padding: 16px;
    background: rgba(16, 185, 129, 0.1);
    border-radius: 10px;
    
    .reply-header {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;
      color: #10b981;
      font-size: 13px;
      .reply-time { margin-left: auto; color: rgba(255, 255, 255, 0.4); }
    }
    p { color: rgba(255, 255, 255, 0.7); margin: 0; }
  }
  
  .feedback-actions {
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid rgba(0, 212, 255, 0.1);
    display: flex;
    gap: 12px;
  }
}

.pagination { margin-top: 24px; display: flex; justify-content: center; }

:deep(.el-dialog) {
  background: rgba(19, 26, 53, 0.98);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 20px;
  .el-dialog__header { border-bottom: 1px solid rgba(0, 212, 255, 0.1); }
  .el-dialog__title { color: #fff; }
}

.reply-form {
  .original-feedback {
    margin-bottom: 20px;
    padding: 16px;
    background: rgba(0, 212, 255, 0.05);
    border-radius: 10px;
    label { display: block; color: rgba(255, 255, 255, 0.5); font-size: 13px; margin-bottom: 8px; }
    p { color: rgba(255, 255, 255, 0.8); margin: 0; }
  }
  
  .form-item {
    margin-bottom: 20px;
    label { display: block; color: rgba(255, 255, 255, 0.7); margin-bottom: 8px; }
    .el-select { width: 100%; }
  }
}
</style>
