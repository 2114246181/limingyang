<template>
  <div class="space-detail-page">
    <!-- Image Gallery -->
    <div class="gallery-section">
      <div class="main-image">
        <img :src="space.images?.[currentImage] || 'https://picsum.photos/800/500?random=1'" alt="parking space" />
        <div class="image-nav">
          <button @click="prevImage"><el-icon><ArrowLeft /></el-icon></button>
          <button @click="nextImage"><el-icon><ArrowRight /></el-icon></button>
        </div>
        <div class="image-indicators">
          <span v-for="(img, index) in 4" :key="index" :class="{ active: currentImage === index }" @click="currentImage = index"></span>
        </div>
      </div>
    </div>

    <div class="detail-content">
      <div class="content-left">
        <!-- Basic Info -->
        <div class="info-card">
          <div class="space-header">
            <div class="space-title">
              <h1>{{ space.title || '红谷滩万达广场停车场' }}</h1>
              <div class="space-tags">
                <span class="tag available">可预约</span>
                <span class="tag indoor">室内</span>
                <span class="tag monitored">有监控</span>
              </div>
            </div>
            <div class="space-rating">
              <div class="rating-score">{{ space.rating || '4.8' }}</div>
              <div class="rating-info">
                <div class="stars">
                  <el-icon v-for="i in 5" :key="i" :class="{ filled: i <= 4 }"><Star /></el-icon>
                </div>
                <span>{{ space.reviewCount || 128 }} 条评价</span>
              </div>
            </div>
          </div>

          <div class="space-location">
            <el-icon><Location /></el-icon>
            <span>{{ space.address || '南昌市红谷滩区红谷中大道1568号' }}</span>
            <el-button type="primary" link>导航</el-button>
          </div>

          <div class="space-features">
            <div class="feature-item">
              <el-icon><Clock /></el-icon>
              <div class="feature-info">
                <span class="feature-label">可用时段</span>
                <span class="feature-value">{{ space.availableTime || '08:00 - 22:00' }}</span>
              </div>
            </div>
            <div class="feature-item">
              <el-icon><Van /></el-icon>
              <div class="feature-info">
                <span class="feature-label">车位类型</span>
                <span class="feature-value">{{ space.type || '标准车位' }}</span>
              </div>
            </div>
            <div class="feature-item">
              <el-icon><Odometer /></el-icon>
              <div class="feature-info">
                <span class="feature-label">车位尺寸</span>
                <span class="feature-value">{{ space.size || '2.5m × 5.5m' }}</span>
              </div>
            </div>
            <div class="feature-item">
              <el-icon><Promotion /></el-icon>
              <div class="feature-info">
                <span class="feature-label">距您距离</span>
                <span class="feature-value">{{ space.distance || '1.2km' }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- Description -->
        <div class="info-card">
          <h3>车位描述</h3>
          <p class="description">
            {{ space.description || '位于红谷滩万达广场地下B1层，车位宽敞，进出方便。停车场配备24小时监控和安保人员，安全有保障。' }}
          </p>
        </div>

        <!-- Facilities -->
        <div class="info-card">
          <h3>配套设施</h3>
          <div class="facilities-grid">
            <div class="facility-item" v-for="(facility, index) in facilities" :key="index">
              <span class="facility-icon">{{ facility.icon }}</span>
              <span class="facility-name">{{ facility.name }}</span>
            </div>
          </div>
        </div>

        <!-- Reviews -->
        <div class="info-card">
          <div class="section-header">
            <h3>用户评价</h3>
            <el-button type="primary" link>查看全部</el-button>
          </div>
          <div class="reviews-list">
            <div class="review-item" v-for="(review, index) in reviews" :key="index">
              <div class="review-header">
                <img :src="review.avatar" alt="avatar" class="review-avatar" />
                <div class="review-user">
                  <span class="user-name">{{ review.username }}</span>
                  <div class="review-stars">
                    <el-icon v-for="i in 5" :key="i" :class="{ filled: i <= review.rating }"><Star /></el-icon>
                  </div>
                </div>
                <span class="review-time">{{ review.time }}</span>
              </div>
              <p class="review-content">{{ review.content }}</p>
            </div>
          </div>
        </div>
      </div>

      <div class="content-right">
        <!-- Booking Card -->
        <div class="booking-card">
          <div class="price-section">
            <span class="price">¥{{ space.price || 8 }}</span>
            <span class="unit">/小时</span>
          </div>

          <div class="booking-form">
            <div class="form-item">
              <label>预约日期</label>
              <el-date-picker v-model="bookingForm.date" type="date" placeholder="选择日期" style="width: 100%" />
            </div>
            <div class="form-item time-range">
              <div class="time-input">
                <label>开始时间</label>
                <el-time-select v-model="bookingForm.startTime" :max-time="bookingForm.endTime" placeholder="开始时间" start="06:00" step="00:30" end="23:30" />
              </div>
              <div class="time-input">
                <label>结束时间</label>
                <el-time-select v-model="bookingForm.endTime" :min-time="bookingForm.startTime" placeholder="结束时间" start="06:00" step="00:30" end="23:30" />
              </div>
            </div>
            <div class="form-item">
              <label>车牌号</label>
              <el-select v-model="bookingForm.plateNumber" placeholder="选择车辆" style="width: 100%">
                <el-option label="赣A88888" value="赣A88888" />
                <el-option label="赣A66666" value="赣A66666" />
              </el-select>
            </div>
          </div>

          <div class="price-breakdown">
            <div class="price-row">
              <span>停车费用</span>
              <span>¥{{ parkingFee }}</span>
            </div>
            <div class="price-row">
              <span>服务费</span>
              <span>¥{{ serviceFee }}</span>
            </div>
            <div class="price-row discount" v-if="discount > 0">
              <span>优惠券</span>
              <span>-¥{{ discount }}</span>
            </div>
            <div class="price-row total">
              <span>合计</span>
              <span>¥{{ totalPrice }}</span>
            </div>
          </div>

          <el-button type="primary" class="book-btn" @click="handleBook">立即预约</el-button>

          <div class="booking-tips">
            <p><el-icon><InfoFilled /></el-icon> 预约成功后请准时到达</p>
            <p><el-icon><InfoFilled /></el-icon> 超时将按小时收费</p>
          </div>
        </div>

        <!-- Owner Card -->
        <div class="owner-card">
          <div class="owner-header">
            <img :src="owner.avatar" alt="owner" class="owner-avatar" />
            <div class="owner-info">
              <span class="owner-name">{{ owner.name }}</span>
              <span class="owner-badge">认证车位主</span>
            </div>
          </div>
          <div class="owner-stats">
            <div class="stat">
              <span class="stat-value">{{ owner.spaces }}</span>
              <span class="stat-label">车位数</span>
            </div>
            <div class="stat">
              <span class="stat-value">{{ owner.orders }}</span>
              <span class="stat-label">成交数</span>
            </div>
            <div class="stat">
              <span class="stat-value">{{ owner.rating }}</span>
              <span class="stat-label">好评率</span>
            </div>
          </div>
          <el-button type="primary" plain class="contact-btn">
            <el-icon><ChatDotRound /></el-icon> 联系车位主
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, ArrowRight, Star, Location, Clock, Van, Odometer, Promotion, InfoFilled, ChatDotRound } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const currentImage = ref(0)

// 南昌市8个模拟车位数据
const mockSpaces = {
  1001: { id: 1001, title: '红谷滩万达广场停车场', address: '南昌市红谷滩区红谷中大道1568号', price: 8, rating: 4.9, reviewCount: 156, owner: '王先生', description: '位于红谷滩万达广场地下B1层，车位宽敞，进出方便。停车场配备24小时监控和安保人员，安全有保障。周边有大型商场、餐饮娱乐设施，适合购物休闲人群使用。' },
  1002: { id: 1002, title: '八一广场地下停车场', address: '南昌市东湖区八一大道376号', price: 10, rating: 4.8, reviewCount: 203, owner: '李女士', description: '位于南昌市中心八一广场地下，交通便利，周边有地铁站。停车场设施完善，有充电桩，适合新能源车主。' },
  1003: { id: 1003, title: '绿地中央广场停车位', address: '南昌市红谷滩区绿地中央广场B1层', price: 6, rating: 4.7, reviewCount: 89, owner: '张先生', description: '绿地中央广场地下停车场，靠近写字楼区域，适合上班族长期停放。有专人管理，安全可靠。' },
  1004: { id: 1004, title: '南昌西站停车场', address: '南昌市红谷滩区西站大街999号', price: 12, rating: 4.6, reviewCount: 312, owner: '赵女士', description: '南昌西站官方停车场，适合接送站或长期停放。24小时营业，有室内和露天车位可选。' },
  1005: { id: 1005, title: '秋水广场地下车库', address: '南昌市红谷滩区赣江中大道', price: 5, rating: 4.8, reviewCount: 178, owner: '陈先生', description: '秋水广场地下停车场，靠近赣江边，环境优美。适合来秋水广场游玩的游客停车。' },
  1006: { id: 1006, title: '滕王阁景区停车场', address: '南昌市东湖区仿古街58号', price: 15, rating: 4.5, reviewCount: 267, owner: '刘女士', description: '滕王阁景区官方停车场，步行5分钟即可到达景区入口。节假日车位紧张，建议提前预约。' },
  1007: { id: 1007, title: '南昌大学前湖校区停车场', address: '南昌市红谷滩区学府大道999号', price: 4, rating: 4.9, reviewCount: 145, owner: '周先生', description: '南昌大学前湖校区停车场，价格实惠，适合来校办事或探访的人员使用。' },
  1008: { id: 1008, title: '铜锣湾广场停车位', address: '南昌市西湖区中山路380号', price: 8, rating: 4.7, reviewCount: 198, owner: '吴女士', description: '铜锣湾广场地下停车场，位于南昌老城区商业中心，周边餐饮购物便利。' }
}

// 根据路由ID获取车位信息
const spaceId = parseInt(route.params.id)
const spaceData = mockSpaces[spaceId] || mockSpaces[1001]

const space = ref({
  id: spaceData.id,
  title: spaceData.title,
  address: spaceData.address,
  price: spaceData.price,
  rating: spaceData.rating,
  reviewCount: spaceData.reviewCount,
  description: spaceData.description
})

const owner = {
  avatar: `https://api.dicebear.com/7.x/avataaars/svg?seed=owner${spaceId % 8 + 1}`,
  name: spaceData.owner,
  spaces: 3 + (spaceId % 5),
  orders: 100 + (spaceId * 23) % 300,
  rating: '98%'
}

const bookingForm = reactive({
  date: '',
  startTime: '09:00',
  endTime: '18:00',
  plateNumber: ''
})

const facilities = [
  { icon: '📹', name: '24小时监控' },
  { icon: '🛡️', name: '安保巡逻' },
  { icon: '💡', name: '照明充足' },
  { icon: '🚗', name: '宽敞车道' },
  { icon: '🔌', name: '充电桩' },
  { icon: '🚿', name: '洗车服务' }
]

const reviews = ref([
  { avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user1', username: '张先生', rating: 5, time: '2天前', content: '车位很好找，停车方便，下次还会来！' },
  { avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user2', username: '李女士', rating: 4, time: '1周前', content: '位置不错，就是高峰期进出有点慢。' }
])

const parkingFee = computed(() => {
  const hours = 9
  return hours * (space.value.price || 8)
})

const serviceFee = computed(() => 2)
const discount = ref(5)
const totalPrice = computed(() => parkingFee.value + serviceFee.value - discount.value)

const prevImage = () => {
  currentImage.value = currentImage.value > 0 ? currentImage.value - 1 : 3
}

const nextImage = () => {
  currentImage.value = currentImage.value < 3 ? currentImage.value + 1 : 0
}

const handleBook = () => {
  if (!bookingForm.date || !bookingForm.plateNumber) {
    ElMessage.warning('请填写完整预约信息')
    return
  }
  // Navigate to payment page with order info
  router.push({
    path: '/payment',
    query: {
      orderId: Date.now(),
      orderNo: 'PK' + Date.now(),
      spaceName: space.value.title,
      address: space.value.address,
      startTime: bookingForm.date + ' ' + bookingForm.startTime,
      endTime: bookingForm.date + ' ' + bookingForm.endTime,
      amount: totalPrice.value
    }
  })
}
</script>

<style lang="scss" scoped>
.space-detail-page {
  max-width: 1200px;
  margin: 0 auto;
}

.gallery-section {
  margin-bottom: 32px;
  
  .main-image {
    position: relative;
    border-radius: 24px;
    overflow: hidden;
    height: 400px;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .image-nav {
      position: absolute;
      top: 50%;
      left: 0;
      right: 0;
      transform: translateY(-50%);
      display: flex;
      justify-content: space-between;
      padding: 0 16px;
      
      button {
        width: 48px;
        height: 48px;
        border-radius: 50%;
        background: rgba(0, 0, 0, 0.5);
        border: none;
        color: #fff;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: all 0.3s;
        
        &:hover {
          background: rgba(0, 212, 255, 0.8);
        }
      }
    }
    
    .image-indicators {
      position: absolute;
      bottom: 20px;
      left: 50%;
      transform: translateX(-50%);
      display: flex;
      gap: 8px;
      
      span {
        width: 8px;
        height: 8px;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.5);
        cursor: pointer;
        transition: all 0.3s;
        
        &.active {
          width: 24px;
          border-radius: 4px;
          background: #00d4ff;
        }
      }
    }
  }
}

.detail-content {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 24px;
}

.info-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 24px;
  
  h3 {
    color: #fff;
    font-size: 18px;
    margin-bottom: 20px;
  }
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h3 {
      margin-bottom: 0;
    }
  }
}

.space-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  
  .space-title {
    h1 {
      font-size: 24px;
      color: #fff;
      margin-bottom: 12px;
    }
    
    .space-tags {
      display: flex;
      gap: 8px;
      
      .tag {
        padding: 4px 12px;
        border-radius: 20px;
        font-size: 12px;
        
        &.available {
          background: rgba(16, 185, 129, 0.2);
          color: #10b981;
        }
        
        &.indoor {
          background: rgba(0, 212, 255, 0.2);
          color: #00d4ff;
        }
        
        &.monitored {
          background: rgba(124, 58, 237, 0.2);
          color: #a78bfa;
        }
      }
    }
  }
  
  .space-rating {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .rating-score {
      font-size: 36px;
      font-weight: 700;
      color: #f59e0b;
    }
    
    .rating-info {
      .stars {
        display: flex;
        gap: 2px;
        margin-bottom: 4px;
        
        .el-icon {
          color: rgba(255, 255, 255, 0.2);
          
          &.filled {
            color: #f59e0b;
          }
        }
      }
      
      span {
        font-size: 12px;
        color: rgba(255, 255, 255, 0.5);
      }
    }
  }
}

.space-location {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px;
  background: rgba(0, 212, 255, 0.05);
  border-radius: 12px;
  margin-bottom: 20px;
  
  .el-icon {
    color: #00d4ff;
  }
  
  span {
    flex: 1;
    color: rgba(255, 255, 255, 0.8);
  }
}

.space-features {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  
  .feature-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px;
    background: rgba(0, 212, 255, 0.03);
    border-radius: 12px;
    
    .el-icon {
      font-size: 24px;
      color: #00d4ff;
    }
    
    .feature-info {
      .feature-label {
        display: block;
        font-size: 12px;
        color: rgba(255, 255, 255, 0.5);
        margin-bottom: 4px;
      }
      
      .feature-value {
        color: #fff;
        font-weight: 600;
      }
    }
  }
}

.description {
  color: rgba(255, 255, 255, 0.7);
  line-height: 1.8;
}

.facilities-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  
  .facility-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 14px;
    background: rgba(0, 212, 255, 0.05);
    border-radius: 12px;
    
    .facility-icon {
      font-size: 20px;
    }
    
    .facility-name {
      color: rgba(255, 255, 255, 0.8);
      font-size: 14px;
    }
  }
}

.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.review-item {
  padding: 16px;
  background: rgba(0, 212, 255, 0.03);
  border-radius: 12px;
  
  .review-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
    
    .review-avatar {
      width: 40px;
      height: 40px;
      border-radius: 10px;
    }
    
    .review-user {
      flex: 1;
      
      .user-name {
        display: block;
        color: #fff;
        font-weight: 600;
        margin-bottom: 4px;
      }
      
      .review-stars {
        display: flex;
        gap: 2px;
        
        .el-icon {
          font-size: 12px;
          color: rgba(255, 255, 255, 0.2);
          
          &.filled {
            color: #f59e0b;
          }
        }
      }
    }
    
    .review-time {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.4);
    }
  }
  
  .review-content {
    color: rgba(255, 255, 255, 0.7);
    font-size: 14px;
    line-height: 1.6;
  }
}

.booking-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 24px;
  position: sticky;
  top: 100px;
}

.price-section {
  text-align: center;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid rgba(0, 212, 255, 0.1);
  
  .price {
    font-size: 36px;
    font-weight: 700;
    background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
  }
  
  .unit {
    color: rgba(255, 255, 255, 0.5);
  }
}

.booking-form {
  margin-bottom: 24px;
  
  .form-item {
    margin-bottom: 16px;
    
    label {
      display: block;
      color: rgba(255, 255, 255, 0.6);
      font-size: 13px;
      margin-bottom: 8px;
    }
    
    &.time-range {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 12px;
    }
  }
}

.price-breakdown {
  margin-bottom: 24px;
  
  .price-row {
    display: flex;
    justify-content: space-between;
    padding: 10px 0;
    color: rgba(255, 255, 255, 0.6);
    font-size: 14px;
    
    &.discount {
      color: #10b981;
    }
    
    &.total {
      border-top: 1px solid rgba(0, 212, 255, 0.1);
      padding-top: 16px;
      margin-top: 8px;
      font-size: 18px;
      font-weight: 700;
      color: #fff;
    }
  }
}

.book-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
  border: none;
  border-radius: 12px;
}

.booking-tips {
  margin-top: 16px;
  
  p {
    display: flex;
    align-items: center;
    gap: 8px;
    color: rgba(255, 255, 255, 0.4);
    font-size: 12px;
    margin-bottom: 8px;
    
    .el-icon {
      color: #00d4ff;
    }
  }
}

.owner-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
  
  .owner-header {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 20px;
    
    .owner-avatar {
      width: 56px;
      height: 56px;
      border-radius: 14px;
    }
    
    .owner-info {
      .owner-name {
        display: block;
        color: #fff;
        font-size: 16px;
        font-weight: 600;
        margin-bottom: 4px;
      }
      
      .owner-badge {
        font-size: 12px;
        color: #00d4ff;
        background: rgba(0, 212, 255, 0.1);
        padding: 2px 8px;
        border-radius: 10px;
      }
    }
  }
  
  .owner-stats {
    display: flex;
    justify-content: space-around;
    padding: 16px 0;
    border-top: 1px solid rgba(0, 212, 255, 0.1);
    border-bottom: 1px solid rgba(0, 212, 255, 0.1);
    margin-bottom: 20px;
    
    .stat {
      text-align: center;
      
      .stat-value {
        display: block;
        font-size: 18px;
        font-weight: 700;
        color: #fff;
      }
      
      .stat-label {
        font-size: 12px;
        color: rgba(255, 255, 255, 0.5);
      }
    }
  }
  
  .contact-btn {
    width: 100%;
  }
}

:deep(.el-input__wrapper), :deep(.el-select__wrapper) {
  background: rgba(0, 212, 255, 0.05);
  border: 1px solid rgba(0, 212, 255, 0.2);
  box-shadow: none;
}
</style>
