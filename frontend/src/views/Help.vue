<template>
  <div class="help-page">
    <div class="page-header">
      <h1>帮助中心</h1>
      <p>常见问题解答与使用指南</p>
    </div>

    <div class="help-grid">
      <!-- 快捷入口 -->
      <div class="quick-entry">
        <div class="entry-item" @click="showFeedback = true">
          <div class="entry-icon feedback">
            <el-icon><EditPen /></el-icon>
          </div>
          <span>意见反馈</span>
        </div>
        <div class="entry-item" @click="showChat = true">
          <div class="entry-icon chat">
            <el-icon><ChatDotRound /></el-icon>
          </div>
          <span>在线客服</span>
        </div>
        <div class="entry-item">
          <div class="entry-icon phone">
            <el-icon><Phone /></el-icon>
          </div>
          <span>400-888-8888</span>
        </div>
      </div>

      <!-- FAQ分类 -->
      <div class="faq-section">
        <div class="faq-categories">
          <button v-for="cat in categories" :key="cat.key" 
                  class="cat-btn" :class="{ active: activeCategory === cat.key }"
                  @click="activeCategory = cat.key">
            <el-icon><component :is="cat.icon" /></el-icon>
            {{ cat.name }}
          </button>
        </div>

        <div class="faq-list">
          <el-collapse v-model="activeFaq" accordion>
            <el-collapse-item v-for="(faq, index) in filteredFaqs" :key="index" :name="index">
              <template #title>
                <div class="faq-title">
                  <el-icon><QuestionFilled /></el-icon>
                  {{ faq.question }}
                </div>
              </template>
              <div class="faq-answer">{{ faq.answer }}</div>
            </el-collapse-item>
          </el-collapse>
        </div>
      </div>
    </div>

    <!-- 意见反馈弹窗 -->
    <el-dialog v-model="showFeedback" title="意见反馈" width="500px" class="tech-dialog">
      <div class="feedback-form">
        <div class="form-item">
          <label>反馈类型</label>
          <el-select v-model="feedbackForm.type" placeholder="请选择反馈类型">
            <el-option label="功能建议" value="suggestion" />
            <el-option label="问题反馈" value="bug" />
            <el-option label="投诉举报" value="complaint" />
            <el-option label="其他" value="other" />
          </el-select>
        </div>
        <div class="form-item">
          <label>反馈内容</label>
          <el-input v-model="feedbackForm.content" type="textarea" :rows="5" 
                    placeholder="请详细描述您的问题或建议..." maxlength="500" show-word-limit />
        </div>
        <div class="form-item">
          <label>联系方式（选填）</label>
          <el-input v-model="feedbackForm.contact" placeholder="手机号或邮箱，方便我们联系您" />
        </div>
      </div>
      <template #footer>
        <el-button @click="showFeedback = false">取消</el-button>
        <el-button type="primary" @click="submitFeedback" :loading="submitting">提交反馈</el-button>
      </template>
    </el-dialog>

    <!-- 在线客服弹窗 -->
    <el-dialog v-model="showChat" title="在线客服" width="450px" class="chat-dialog">
      <div class="chat-container">
        <div class="chat-messages" ref="chatMessagesRef">
          <div v-for="(msg, index) in chatHistory" :key="index" 
               class="chat-message" :class="msg.type">
            <div class="message-avatar">
              <el-icon v-if="msg.type === 'bot'"><Service /></el-icon>
              <el-icon v-else><User /></el-icon>
            </div>
            <div class="message-content">
              <p>{{ msg.content }}</p>
              <span class="message-time">{{ msg.time }}</span>
            </div>
          </div>
        </div>
        <div class="chat-input">
          <el-input v-model="chatInput" placeholder="输入您的问题..." 
                    @keyup.enter="sendMessage" />
          <el-button type="primary" @click="sendMessage">
            <el-icon><Promotion /></el-icon>
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { EditPen, ChatDotRound, Phone, QuestionFilled, User, Service, Promotion,
         Car, Wallet, Document, Setting } from '@element-plus/icons-vue'
import request from '../utils/request'

const activeCategory = ref('booking')
const activeFaq = ref(0)
const showFeedback = ref(false)
const showChat = ref(false)
const submitting = ref(false)
const chatInput = ref('')
const chatMessagesRef = ref(null)

const feedbackForm = ref({
  type: 'suggestion',
  content: '',
  contact: ''
})

const categories = [
  { key: 'booking', name: '预约相关', icon: 'Car' },
  { key: 'payment', name: '支付问题', icon: 'Wallet' },
  { key: 'order', name: '订单管理', icon: 'Document' },
  { key: 'account', name: '账户设置', icon: 'Setting' }
]

const faqs = [
  { category: 'booking', question: '如何预约车位？', answer: '在首页或地图页面找到心仪的车位，点击进入详情页，选择预约时间段后点击"立即预约"，完成支付即可成功预约。' },
  { category: 'booking', question: '可以提前多久预约车位？', answer: '您可以提前7天预约车位，最短预约时长为1小时，最长为24小时。' },
  { category: 'booking', question: '如何取消预约？', answer: '在"我的订单"中找到对应订单，点击"取消订单"。预约开始前30分钟可免费取消，之后取消将收取一定手续费。' },
  { category: 'payment', question: '支持哪些支付方式？', answer: '目前支持微信支付、支付宝支付和账户余额支付三种方式。' },
  { category: 'payment', question: '如何充值账户余额？', answer: '进入"我的钱包"页面，点击"充值"按钮，选择充值金额和支付方式即可完成充值。' },
  { category: 'payment', question: '支付失败怎么办？', answer: '请检查网络连接和支付账户余额，如仍有问题请联系在线客服。' },
  { category: 'order', question: '如何查看我的订单？', answer: '点击导航栏的"我的预约"即可查看所有订单记录，包括进行中和历史订单。' },
  { category: 'order', question: '订单超时未支付会怎样？', answer: '订单创建后15分钟内未支付将自动取消，车位将重新开放预约。' },
  { category: 'account', question: '如何修改个人信息？', answer: '点击右上角头像，选择"个人中心"，即可修改头像、昵称、手机号等信息。' },
  { category: 'account', question: '忘记密码怎么办？', answer: '在登录页面点击"忘记密码"，通过手机验证码重置密码。' }
]

const filteredFaqs = computed(() => faqs.filter(f => f.category === activeCategory.value))

const chatHistory = ref([
  { type: 'bot', content: '您好！我是智慧停车智能客服，请问有什么可以帮助您的？', time: formatTime() }
])

function formatTime() {
  return new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const autoReplies = {
  '预约': '预约车位很简单：在首页找到车位 → 选择时间 → 点击预约 → 完成支付即可。',
  '支付': '我们支持微信、支付宝和余额支付。如支付遇到问题，请检查网络和账户余额。',
  '取消': '在"我的订单"中找到订单，点击取消即可。预约前30分钟可免费取消。',
  '退款': '取消订单后，退款将在1-3个工作日内原路返回。',
  '充值': '进入"我的钱包"，点击充值，选择金额和支付方式即可。',
  '车位': '您可以在首页浏览推荐车位，或使用地图功能查找附近车位。',
  '客服': '人工客服工作时间：9:00-21:00，您也可以拨打400-888-8888。'
}

const sendMessage = () => {
  if (!chatInput.value.trim()) return
  
  chatHistory.value.push({
    type: 'user',
    content: chatInput.value,
    time: formatTime()
  })
  
  const userMsg = chatInput.value
  chatInput.value = ''
  
  setTimeout(() => {
    let reply = '抱歉，我没有理解您的问题。您可以尝试咨询：预约、支付、取消、退款、充值等问题，或联系人工客服。'
    for (const [key, value] of Object.entries(autoReplies)) {
      if (userMsg.includes(key)) {
        reply = value
        break
      }
    }
    chatHistory.value.push({ type: 'bot', content: reply, time: formatTime() })
    nextTick(() => {
      const container = document.querySelector('.chat-messages')
      if (container) container.scrollTop = container.scrollHeight
    })
  }, 800)
}

const submitFeedback = async () => {
  if (!feedbackForm.value.content.trim()) {
    ElMessage.warning('请输入反馈内容')
    return
  }
  submitting.value = true
  try {
    await request.post('/feedback/submit', feedbackForm.value)
    ElMessage.success('反馈提交成功，感谢您的宝贵意见！')
    showFeedback.value = false
    feedbackForm.value = { type: 'suggestion', content: '', contact: '' }
  } catch (e) {
    ElMessage.error('提交失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
.help-page {
  max-width: 1000px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 32px;
  h1 { font-size: 28px; color: #fff; margin-bottom: 8px; }
  p { color: rgba(255, 255, 255, 0.5); }
}

.quick-entry {
  display: flex;
  gap: 20px;
  margin-bottom: 32px;
  
  .entry-item {
    flex: 1;
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 24px;
    background: rgba(19, 26, 53, 0.8);
    border: 1px solid rgba(0, 212, 255, 0.15);
    border-radius: 16px;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      border-color: #00d4ff;
      transform: translateY(-4px);
    }
    
    .entry-icon {
      width: 52px; height: 52px;
      border-radius: 14px;
      display: flex;
      align-items: center;
      justify-content: center;
      .el-icon { font-size: 24px; color: #fff; }
      
      &.feedback { background: linear-gradient(135deg, #00d4ff 0%, #0099cc 100%); }
      &.chat { background: linear-gradient(135deg, #10b981 0%, #059669 100%); }
      &.phone { background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%); }
    }
    
    span { color: #fff; font-size: 16px; font-weight: 600; }
  }
}

.faq-section {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
}

.faq-categories {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  
  .cat-btn {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 12px 20px;
    background: rgba(0, 212, 255, 0.05);
    border: 1px solid rgba(0, 212, 255, 0.2);
    border-radius: 10px;
    color: rgba(255, 255, 255, 0.7);
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover, &.active {
      background: rgba(0, 212, 255, 0.15);
      border-color: #00d4ff;
      color: #00d4ff;
    }
  }
}

.faq-list {
  :deep(.el-collapse) {
    border: none;
    
    .el-collapse-item {
      margin-bottom: 12px;
      background: rgba(0, 212, 255, 0.03);
      border-radius: 12px;
      overflow: hidden;
      
      .el-collapse-item__header {
        background: transparent;
        border: none;
        padding: 16px 20px;
        color: #fff;
        font-size: 15px;
      }
      
      .el-collapse-item__wrap {
        background: transparent;
        border: none;
      }
      
      .el-collapse-item__content {
        padding: 0 20px 16px;
        color: rgba(255, 255, 255, 0.6);
        line-height: 1.8;
      }
    }
  }
  
  .faq-title {
    display: flex;
    align-items: center;
    gap: 10px;
    .el-icon { color: #00d4ff; }
  }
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

.feedback-form {
  .form-item {
    margin-bottom: 20px;
    
    label {
      display: block;
      color: rgba(255, 255, 255, 0.7);
      margin-bottom: 8px;
      font-size: 14px;
    }
    
    .el-select, .el-input { width: 100%; }
  }
}

.chat-container {
  height: 400px;
  display: flex;
  flex-direction: column;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.chat-message {
  display: flex;
  gap: 12px;
  
  &.user {
    flex-direction: row-reverse;
    .message-content {
      background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
      p { color: #fff; }
    }
  }
  
  .message-avatar {
    width: 36px; height: 36px;
    border-radius: 10px;
    background: rgba(0, 212, 255, 0.2);
    display: flex;
    align-items: center;
    justify-content: center;
    .el-icon { color: #00d4ff; }
  }
  
  .message-content {
    max-width: 70%;
    padding: 12px 16px;
    background: rgba(0, 212, 255, 0.1);
    border-radius: 12px;
    
    p { color: rgba(255, 255, 255, 0.9); margin: 0 0 4px; line-height: 1.5; }
    .message-time { font-size: 11px; color: rgba(255, 255, 255, 0.4); }
  }
}

.chat-input {
  display: flex;
  gap: 12px;
  padding: 16px;
  border-top: 1px solid rgba(0, 212, 255, 0.1);
  
  .el-input { flex: 1; }
}
</style>
