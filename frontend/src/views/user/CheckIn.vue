<template>
  <div class="checkin-page">
    <div class="page-header">
      <div class="back-btn" @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
      </div>
      <h1>履约打卡</h1>
    </div>

    <!-- 订单信息 -->
    <div class="order-card">
      <div class="order-header">
        <span class="order-no">订单号: {{ orderInfo.orderNo }}</span>
        <el-tag :type="orderInfo.checkInStatus === 'checked' ? 'success' : 'warning'" size="small">
          {{ orderInfo.checkInStatus === 'checked' ? '已打卡' : '待打卡' }}
        </el-tag>
      </div>
      <div class="order-info">
        <h3>{{ orderInfo.spaceName }}</h3>
        <p><el-icon><Location /></el-icon> {{ orderInfo.address }}</p>
        <p><el-icon><Clock /></el-icon> {{ orderInfo.startTime }} - {{ orderInfo.endTime }}</p>
      </div>
    </div>

    <!-- 打卡流程 -->
    <div class="checkin-steps">
      <el-steps :active="currentStep" finish-status="success" align-center>
        <el-step title="到达打卡" description="拍照+定位" />
        <el-step title="车主确认" description="等待确认" />
        <el-step title="使用车位" description="停车中" />
        <el-step title="离场打卡" description="完成订单" />
      </el-steps>
    </div>

    <!-- 到达打卡 -->
    <div class="checkin-section" v-if="currentStep === 0">
      <h3>📍 到达车位打卡</h3>
      <p class="section-desc">请在到达车位后拍照并获取定位，作为履约凭证</p>
      
      <div class="location-info" v-if="currentLocation">
        <div class="location-icon">
          <el-icon><Location /></el-icon>
        </div>
        <div class="location-detail">
          <span class="address">{{ currentAddress || '正在获取地址...' }}</span>
          <span class="coords">{{ currentLocation[0].toFixed(6) }}, {{ currentLocation[1].toFixed(6) }}</span>
        </div>
        <el-button size="small" @click="getLocation">刷新定位</el-button>
      </div>
      <div class="location-loading" v-else>
        <el-icon class="loading"><Loading /></el-icon>
        <span>正在获取定位...</span>
      </div>

      <div class="photo-upload">
        <h4>拍摄车位照片（至少1张）</h4>
        <div class="photo-grid">
          <div class="photo-item" v-for="(photo, index) in photos" :key="index">
            <img :src="photo" alt="" />
            <div class="photo-delete" @click="removePhoto(index)">
              <el-icon><Close /></el-icon>
            </div>
          </div>
          <div class="photo-add" @click="takePhoto" v-if="photos.length < 3">
            <el-icon><Camera /></el-icon>
            <span>拍照</span>
          </div>
        </div>
        <input type="file" ref="fileInput" accept="image/*" capture="environment" @change="handleFileChange" style="display: none" />
      </div>

      <el-button type="primary" class="submit-btn" :disabled="!canSubmitCheckIn" @click="submitCheckIn">
        <el-icon><CircleCheck /></el-icon> 确认到达打卡
      </el-button>
    </div>

    <!-- 等待车主确认 -->
    <div class="waiting-section" v-if="currentStep === 1">
      <div class="waiting-icon">
        <el-icon class="loading"><Loading /></el-icon>
      </div>
      <h3>等待车主确认</h3>
      <p>您的到达打卡已提交，请等待车主确认</p>
      <div class="checkin-evidence">
        <h4>您的打卡记录</h4>
        <div class="evidence-images">
          <el-image v-for="(photo, index) in checkInData.images" :key="index" :src="photo" fit="cover" />
        </div>
        <p><el-icon><Location /></el-icon> {{ checkInData.address }}</p>
        <p><el-icon><Clock /></el-icon> {{ checkInData.time }}</p>
      </div>
    </div>

    <!-- 使用中 -->
    <div class="using-section" v-if="currentStep === 2">
      <div class="using-icon">🚗</div>
      <h3>车位使用中</h3>
      <p>车主已确认您的到达，请在预约时间内使用车位</p>
      <div class="time-remaining">
        <span class="label">剩余时间</span>
        <span class="time">{{ remainingTime }}</span>
      </div>
      <el-button type="primary" class="checkout-btn" @click="currentStep = 3">
        提前离场
      </el-button>
    </div>

    <!-- 离场打卡 -->
    <div class="checkin-section" v-if="currentStep === 3">
      <h3>👋 离场打卡</h3>
      <p class="section-desc">请在离开车位前拍照确认，完成订单</p>
      
      <div class="photo-upload">
        <h4>拍摄离场照片（可选）</h4>
        <div class="photo-grid">
          <div class="photo-item" v-for="(photo, index) in checkoutPhotos" :key="index">
            <img :src="photo" alt="" />
            <div class="photo-delete" @click="checkoutPhotos.splice(index, 1)">
              <el-icon><Close /></el-icon>
            </div>
          </div>
          <div class="photo-add" @click="takeCheckoutPhoto" v-if="checkoutPhotos.length < 2">
            <el-icon><Camera /></el-icon>
            <span>拍照</span>
          </div>
        </div>
        <input type="file" ref="checkoutFileInput" accept="image/*" capture="environment" @change="handleCheckoutFileChange" style="display: none" />
      </div>

      <el-button type="primary" class="submit-btn" @click="submitCheckOut">
        <el-icon><CircleCheck /></el-icon> 确认离场
      </el-button>
    </div>

    <!-- 完成 -->
    <div class="complete-section" v-if="currentStep === 4">
      <div class="complete-icon">✅</div>
      <h3>订单已完成</h3>
      <p>感谢您的使用，期待下次光临！</p>
      <el-button type="primary" @click="$router.push('/my-orders')">查看订单</el-button>
      <el-button @click="$router.push('/')">返回首页</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Location, Clock, Camera, Close, CircleCheck, Loading } from '@element-plus/icons-vue'

const route = useRoute()
const currentStep = ref(0)
const currentLocation = ref(null)
const currentAddress = ref('')
const photos = ref([])
const checkoutPhotos = ref([])
const fileInput = ref(null)
const checkoutFileInput = ref(null)
const remainingTime = ref('02:30:00')

const orderInfo = ref({
  id: route.query.orderId || 1,
  orderNo: route.query.orderNo || 'PK' + Date.now(),
  spaceName: route.query.spaceName || '阳光花园地下停车场A区',
  address: route.query.address || '阳光花园小区地下一层A区12号',
  startTime: route.query.startTime || '2024-12-30 09:00',
  endTime: route.query.endTime || '2024-12-30 12:00',
  checkInStatus: 'pending'
})

const checkInData = ref({
  images: [],
  address: '',
  location: '',
  time: ''
})

const canSubmitCheckIn = computed(() => {
  return currentLocation.value && photos.value.length > 0
})

const getLocation = () => {
  if (!window.AMap) {
    ElMessage.warning('地图服务未加载')
    return
  }
  
  const geolocation = new AMap.Geolocation({
    enableHighAccuracy: true,
    timeout: 10000
  })
  
  geolocation.getCurrentPosition((status, result) => {
    if (status === 'complete') {
      currentLocation.value = [result.position.lng, result.position.lat]
      // 逆地理编码获取地址
      const geocoder = new AMap.Geocoder()
      geocoder.getAddress(currentLocation.value, (status, result) => {
        if (status === 'complete') {
          currentAddress.value = result.regeocode.formattedAddress
        }
      })
      ElMessage.success('定位成功')
    } else {
      ElMessage.error('定位失败，请检查定位权限')
    }
  })
}

const takePhoto = () => {
  fileInput.value?.click()
}

const takeCheckoutPhoto = () => {
  checkoutFileInput.value?.click()
}

const handleFileChange = (e) => {
  const file = e.target.files[0]
  if (file) {
    const reader = new FileReader()
    reader.onload = (e) => {
      photos.value.push(e.target.result)
    }
    reader.readAsDataURL(file)
  }
  e.target.value = ''
}

const handleCheckoutFileChange = (e) => {
  const file = e.target.files[0]
  if (file) {
    const reader = new FileReader()
    reader.onload = (e) => {
      checkoutPhotos.value.push(e.target.result)
    }
    reader.readAsDataURL(file)
  }
  e.target.value = ''
}

const removePhoto = (index) => {
  photos.value.splice(index, 1)
}

const submitCheckIn = () => {
  if (!canSubmitCheckIn.value) {
    ElMessage.warning('请先获取定位并拍摄照片')
    return
  }
  
  checkInData.value = {
    images: [...photos.value],
    address: currentAddress.value,
    location: `${currentLocation.value[0]},${currentLocation.value[1]}`,
    time: new Date().toLocaleString('zh-CN')
  }
  
  ElMessage.success('打卡成功，等待车主确认')
  currentStep.value = 1
  
  // 模拟车主确认（3秒后）
  setTimeout(() => {
    ElMessage.success('车主已确认您的到达')
    currentStep.value = 2
  }, 3000)
}

const submitCheckOut = () => {
  ElMessage.success('离场打卡成功，订单已完成')
  currentStep.value = 4
}

onMounted(() => {
  getLocation()
})
</script>

<style lang="scss" scoped>
.checkin-page {
  min-height: 100vh;
  background: #0a0e27;
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  
  .back-btn {
    width: 40px; height: 40px;
    border-radius: 10px;
    background: rgba(0, 212, 255, 0.1);
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    .el-icon { color: #00d4ff; font-size: 20px; }
  }
  
  h1 { color: #fff; font-size: 20px; }
}

.order-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 24px;
  
  .order-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    .order-no { color: rgba(255, 255, 255, 0.6); font-size: 13px; }
  }
  
  .order-info {
    h3 { color: #fff; font-size: 16px; margin-bottom: 10px; }
    p {
      display: flex;
      align-items: center;
      gap: 6px;
      color: rgba(255, 255, 255, 0.5);
      font-size: 13px;
      margin-bottom: 6px;
      .el-icon { color: #00d4ff; }
    }
  }
}

.checkin-steps {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
  
  :deep(.el-step__title) { color: rgba(255, 255, 255, 0.7); font-size: 13px; }
  :deep(.el-step__description) { color: rgba(255, 255, 255, 0.4); }
  :deep(.el-step__head.is-finish) { color: #10b981; border-color: #10b981; }
  :deep(.el-step__title.is-finish) { color: #10b981; }
}

.checkin-section {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 16px;
  padding: 24px;
  
  h3 { color: #fff; font-size: 18px; margin-bottom: 8px; }
  .section-desc { color: rgba(255, 255, 255, 0.5); margin-bottom: 24px; }
}

.location-info {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(0, 212, 255, 0.1);
  border-radius: 12px;
  margin-bottom: 24px;
  
  .location-icon {
    width: 48px; height: 48px;
    background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    .el-icon { font-size: 24px; color: #fff; }
  }
  
  .location-detail {
    flex: 1;
    .address { display: block; color: #fff; font-size: 14px; margin-bottom: 4px; }
    .coords { color: rgba(255, 255, 255, 0.4); font-size: 12px; }
  }
}

.location-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 24px;
  color: rgba(255, 255, 255, 0.6);
  
  .loading { animation: spin 1s linear infinite; }
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.photo-upload {
  margin-bottom: 24px;
  
  h4 { color: rgba(255, 255, 255, 0.8); font-size: 14px; margin-bottom: 16px; }
}

.photo-grid {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.photo-item {
  width: 100px; height: 100px;
  border-radius: 12px;
  overflow: hidden;
  position: relative;
  
  img { width: 100%; height: 100%; object-fit: cover; }
  
  .photo-delete {
    position: absolute;
    top: 4px; right: 4px;
    width: 24px; height: 24px;
    background: rgba(0, 0, 0, 0.6);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    .el-icon { color: #fff; font-size: 14px; }
  }
}

.photo-add {
  width: 100px; height: 100px;
  border: 2px dashed rgba(0, 212, 255, 0.3);
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.3s;
  
  .el-icon { font-size: 28px; color: rgba(0, 212, 255, 0.5); }
  span { color: rgba(255, 255, 255, 0.5); font-size: 13px; }
  
  &:hover { border-color: #00d4ff; background: rgba(0, 212, 255, 0.05); }
}

.submit-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
  border-radius: 12px;
  background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
  border: none;
}

.waiting-section, .using-section, .complete-section {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 16px;
  padding: 40px 24px;
  text-align: center;
  
  h3 { color: #fff; font-size: 20px; margin: 16px 0 8px; }
  p { color: rgba(255, 255, 255, 0.5); margin-bottom: 24px; }
}

.waiting-icon, .using-icon, .complete-icon {
  font-size: 48px;
  .loading { font-size: 48px; color: #00d4ff; animation: spin 2s linear infinite; }
}

.checkin-evidence {
  text-align: left;
  padding: 20px;
  background: rgba(0, 212, 255, 0.05);
  border-radius: 12px;
  margin-top: 24px;
  
  h4 { color: #fff; font-size: 14px; margin-bottom: 12px; }
  
  .evidence-images {
    display: flex;
    gap: 10px;
    margin-bottom: 12px;
    .el-image { width: 80px; height: 80px; border-radius: 8px; }
  }
  
  p {
    display: flex;
    align-items: center;
    gap: 6px;
    color: rgba(255, 255, 255, 0.6);
    font-size: 13px;
    margin-bottom: 6px;
    .el-icon { color: #00d4ff; }
  }
}

.time-remaining {
  padding: 20px;
  background: rgba(0, 212, 255, 0.1);
  border-radius: 12px;
  margin-bottom: 24px;
  
  .label { display: block; color: rgba(255, 255, 255, 0.5); font-size: 13px; margin-bottom: 8px; }
  .time { font-size: 36px; font-weight: 700; color: #00d4ff; }
}

.checkout-btn {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  border: none;
}
</style>
