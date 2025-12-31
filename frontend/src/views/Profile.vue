<template>
  <div class="profile-page">
    <div class="profile-header">
      <div class="profile-bg"></div>
      <div class="profile-info">
        <div class="avatar-section">
          <div class="avatar-wrapper">
            <img :src="user?.avatar || 'https://api.dicebear.com/7.x/avataaars/svg?seed=' + user?.username" alt="avatar" />
            <div class="avatar-edit" @click="showAvatarDialog = true">
              <el-icon><Camera /></el-icon>
            </div>
          </div>
          <div class="user-info">
            <h1>{{ user?.username || '用户' }}</h1>
            <div class="user-tags">
              <span class="tag" :class="user?.role === 1 ? 'owner' : 'user'">
                {{ user?.role === 1 ? '车位主' : '普通用户' }}
              </span>
              <span class="tag vip" v-if="user?.vipLevel">VIP {{ user?.vipLevel }}</span>
            </div>
            <p class="join-date">加入时间: {{ user?.createTime || '2024-01-01' }}</p>
          </div>
        </div>
        <div class="profile-stats">
          <div class="stat-item">
            <span class="stat-value">{{ stats.orders }}</span>
            <span class="stat-label">订单数</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ stats.spaces }}</span>
            <span class="stat-label">车位数</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ stats.reviews }}</span>
            <span class="stat-label">评价数</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ stats.credit }}</span>
            <span class="stat-label">信用分</span>
          </div>
        </div>
      </div>
    </div>

    <div class="profile-content">
      <div class="content-left">
        <!-- Basic Info Card -->
        <div class="info-card">
          <div class="card-header">
            <h3><el-icon><User /></el-icon> 基本信息</h3>
            <el-button type="primary" plain size="small" @click="editMode = !editMode">
              {{ editMode ? '取消' : '编辑' }}
            </el-button>
          </div>
          <div class="info-form">
            <div class="form-item">
              <label>用户名</label>
              <el-input v-model="form.username" :disabled="!editMode" placeholder="请输入用户名" />
            </div>
            <div class="form-item">
              <label>真实姓名</label>
              <el-input v-model="form.realName" :disabled="!editMode" placeholder="请输入真实姓名" />
            </div>
            <div class="form-item">
              <label>手机号码</label>
              <el-input v-model="form.phone" :disabled="!editMode" placeholder="请输入手机号码" />
            </div>
            <div class="form-item">
              <label>电子邮箱</label>
              <el-input v-model="form.email" :disabled="!editMode" placeholder="请输入电子邮箱" />
            </div>
            <div class="form-item">
              <label>性别</label>
              <el-radio-group v-model="form.gender" :disabled="!editMode">
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
                <el-radio :label="0">保密</el-radio>
              </el-radio-group>
            </div>
            <div class="form-item full">
              <label>个人简介</label>
              <el-input v-model="form.bio" type="textarea" :rows="3" :disabled="!editMode" placeholder="介绍一下自己吧" />
            </div>
            <div class="form-actions" v-if="editMode">
              <el-button type="primary" @click="handleSave">保存修改</el-button>
            </div>
          </div>
        </div>

        <!-- Vehicle Info Card -->
        <div class="info-card">
          <div class="card-header">
            <h3><el-icon><Van /></el-icon> 我的车辆</h3>
            <el-button type="primary" plain size="small" @click="showVehicleDialog = true">
              <el-icon><Plus /></el-icon> 添加车辆
            </el-button>
          </div>
          <div class="vehicle-list">
            <div class="vehicle-item" v-for="(vehicle, index) in vehicles" :key="index">
              <div class="vehicle-icon">
                <el-icon><Van /></el-icon>
              </div>
              <div class="vehicle-info">
                <span class="plate">{{ vehicle.plate }}</span>
                <span class="model">{{ vehicle.brand }} {{ vehicle.model }}</span>
              </div>
              <div class="vehicle-actions">
                <el-tag v-if="vehicle.isDefault" type="success" size="small">默认</el-tag>
                <el-button type="danger" plain size="small" circle>
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="content-right">
        <!-- Quick Actions -->
        <div class="quick-card">
          <h3>快捷操作</h3>
          <div class="quick-actions">
            <router-link to="/my-orders" class="quick-item">
              <el-icon><Document /></el-icon>
              <span>我的订单</span>
            </router-link>
            <router-link to="/wallet" class="quick-item">
              <el-icon><Wallet /></el-icon>
              <span>我的钱包</span>
            </router-link>
            <router-link to="/messages" class="quick-item">
              <el-icon><ChatDotRound /></el-icon>
              <span>消息中心</span>
            </router-link>
            <router-link to="/settings" class="quick-item">
              <el-icon><Setting /></el-icon>
              <span>账户设置</span>
            </router-link>
          </div>
        </div>

        <!-- Achievement Card -->
        <div class="achievement-card">
          <h3>我的成就</h3>
          <div class="achievement-list">
            <div class="achievement-item unlocked">
              <div class="achievement-icon">🎯</div>
              <span>首次预约</span>
            </div>
            <div class="achievement-item unlocked">
              <div class="achievement-icon">⭐</div>
              <span>五星好评</span>
            </div>
            <div class="achievement-item">
              <div class="achievement-icon">🏆</div>
              <span>预约达人</span>
            </div>
            <div class="achievement-item">
              <div class="achievement-icon">💎</div>
              <span>VIP会员</span>
            </div>
          </div>
        </div>

        <!-- Recent Activity -->
        <div class="activity-card">
          <h3>最近动态</h3>
          <div class="activity-list">
            <div class="activity-item" v-for="(activity, index) in activities" :key="index">
              <div class="activity-dot" :class="activity.type"></div>
              <div class="activity-content">
                <p>{{ activity.content }}</p>
                <span>{{ activity.time }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Vehicle Dialog -->
    <el-dialog v-model="showVehicleDialog" title="添加车辆" width="480px">
      <el-form :model="vehicleForm" label-position="top">
        <el-form-item label="车牌号">
          <el-input v-model="vehicleForm.plate" placeholder="请输入车牌号" />
        </el-form-item>
        <el-form-item label="品牌">
          <el-input v-model="vehicleForm.brand" placeholder="请输入车辆品牌" />
        </el-form-item>
        <el-form-item label="型号">
          <el-input v-model="vehicleForm.model" placeholder="请输入车辆型号" />
        </el-form-item>
        <el-form-item label="设为默认车辆">
          <el-switch v-model="vehicleForm.isDefault" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showVehicleDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAddVehicle">确认添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { User, Camera, Van, Plus, Delete, Document, Wallet, ChatDotRound, Setting } from '@element-plus/icons-vue'

const userStore = useUserStore()
const user = ref(null)
const editMode = ref(false)
const showAvatarDialog = ref(false)
const showVehicleDialog = ref(false)

const stats = reactive({ orders: 12, spaces: 2, reviews: 8, credit: 98 })

const form = reactive({
  username: '',
  realName: '',
  phone: '',
  email: '',
  gender: 0,
  bio: ''
})

const vehicleForm = reactive({
  plate: '',
  brand: '',
  model: '',
  isDefault: false
})

const vehicles = ref([
  { plate: '京A88888', brand: '特斯拉', model: 'Model 3', isDefault: true },
  { plate: '京B66666', brand: '比亚迪', model: '汉EV', isDefault: false }
])

const activities = ref([
  { type: 'order', content: '预约了朝阳区车位', time: '2小时前' },
  { type: 'review', content: '收到一条五星好评', time: '1天前' },
  { type: 'wallet', content: '充值 ¥100.00', time: '3天前' }
])

onMounted(async () => {
  user.value = await userStore.getInfo()
  if (user.value) {
    form.username = user.value.username
    form.phone = user.value.phone
    form.email = user.value.email
  }
})

const handleSave = () => {
  ElMessage.success('保存成功')
  editMode.value = false
}

const handleAddVehicle = () => {
  vehicles.value.push({ ...vehicleForm })
  ElMessage.success('添加成功')
  showVehicleDialog.value = false
}
</script>

<style lang="scss" scoped>
.profile-page {
  max-width: 1200px;
  margin: 0 auto;
}

.profile-header {
  position: relative;
  margin-bottom: 32px;
  border-radius: 24px;
  overflow: hidden;
  
  .profile-bg {
    height: 200px;
    background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 50%, #ec4899 100%);
  }
  
  .profile-info {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    padding: 0 32px 24px;
    margin-top: -60px;
    position: relative;
  }
}

.avatar-section {
  display: flex;
  align-items: flex-end;
  gap: 24px;
  
  .avatar-wrapper {
    position: relative;
    
    img {
      width: 120px;
      height: 120px;
      border-radius: 24px;
      border: 4px solid #131a35;
      object-fit: cover;
    }
    
    .avatar-edit {
      position: absolute;
      bottom: 0;
      right: 0;
      width: 36px;
      height: 36px;
      background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      
      .el-icon {
        color: #fff;
        font-size: 16px;
      }
    }
  }
  
  .user-info {
    h1 {
      font-size: 28px;
      color: #fff;
      margin-bottom: 8px;
    }
    
    .user-tags {
      display: flex;
      gap: 8px;
      margin-bottom: 8px;
      
      .tag {
        padding: 4px 12px;
        border-radius: 20px;
        font-size: 12px;
        
        &.owner {
          background: rgba(0, 212, 255, 0.2);
          color: #00d4ff;
        }
        
        &.user {
          background: rgba(124, 58, 237, 0.2);
          color: #a78bfa;
        }
        
        &.vip {
          background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
          color: #fff;
        }
      }
    }
    
    .join-date {
      color: rgba(255, 255, 255, 0.5);
      font-size: 13px;
    }
  }
}

.profile-stats {
  display: flex;
  gap: 32px;
  background: rgba(19, 26, 53, 0.9);
  padding: 20px 32px;
  border-radius: 16px;
  border: 1px solid rgba(0, 212, 255, 0.2);
  
  .stat-item {
    text-align: center;
    
    .stat-value {
      display: block;
      font-size: 24px;
      font-weight: 700;
      color: #00d4ff;
    }
    
    .stat-label {
      font-size: 13px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.profile-content {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 24px;
}

.info-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 24px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    
    h3 {
      display: flex;
      align-items: center;
      gap: 8px;
      color: #fff;
      font-size: 18px;
      
      .el-icon {
        color: #00d4ff;
      }
    }
  }
}

.info-form {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  
  .form-item {
    &.full {
      grid-column: span 2;
    }
    
    label {
      display: block;
      color: rgba(255, 255, 255, 0.6);
      font-size: 13px;
      margin-bottom: 8px;
    }
  }
  
  .form-actions {
    grid-column: span 2;
    text-align: right;
  }
}

.vehicle-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.vehicle-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(0, 212, 255, 0.05);
  border-radius: 12px;
  
  .vehicle-icon {
    width: 48px;
    height: 48px;
    background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .el-icon {
      font-size: 24px;
      color: #fff;
    }
  }
  
  .vehicle-info {
    flex: 1;
    
    .plate {
      display: block;
      font-size: 16px;
      font-weight: 600;
      color: #fff;
    }
    
    .model {
      font-size: 13px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
  
  .vehicle-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

.quick-card, .achievement-card, .activity-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 24px;
  
  h3 {
    color: #fff;
    font-size: 16px;
    margin-bottom: 20px;
  }
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  
  .quick-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    padding: 20px;
    background: rgba(0, 212, 255, 0.05);
    border-radius: 12px;
    text-decoration: none;
    transition: all 0.3s;
    
    .el-icon {
      font-size: 24px;
      color: #00d4ff;
    }
    
    span {
      font-size: 13px;
      color: rgba(255, 255, 255, 0.7);
    }
    
    &:hover {
      background: rgba(0, 212, 255, 0.1);
      transform: translateY(-2px);
    }
  }
}

.achievement-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  
  .achievement-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    padding: 16px;
    background: rgba(255, 255, 255, 0.03);
    border-radius: 12px;
    opacity: 0.4;
    
    &.unlocked {
      opacity: 1;
      background: rgba(0, 212, 255, 0.05);
    }
    
    .achievement-icon {
      font-size: 28px;
    }
    
    span {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.7);
    }
  }
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.activity-item {
  display: flex;
  gap: 12px;
  
  .activity-dot {
    width: 10px;
    height: 10px;
    border-radius: 50%;
    margin-top: 6px;
    
    &.order { background: #00d4ff; }
    &.review { background: #10b981; }
    &.wallet { background: #f59e0b; }
  }
  
  .activity-content {
    p {
      color: #fff;
      font-size: 14px;
      margin-bottom: 4px;
    }
    
    span {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.4);
    }
  }
}

:deep(.el-input__wrapper) {
  background: rgba(0, 212, 255, 0.05);
  border: 1px solid rgba(0, 212, 255, 0.2);
  box-shadow: none;
}

:deep(.el-textarea__inner) {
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
