<template>
  <div class="home-page">
    <!-- Hero Section -->
    <section class="hero-section">
      <div class="hero-content">
        <h1>智能停车，<span class="gradient-text">触手可及</span></h1>
        <p>便捷的智慧停车平台，为您提供最优质的停车体验</p>
        <div class="hero-search">
          <div class="search-input-wrapper">
            <div class="search-input">
              <el-icon><Location /></el-icon>
              <input type="text" v-model="keyword" placeholder="输入地址或车位名称搜索..." 
                     @input="handleSearchInput" 
                     @keyup.enter="handleSearchEnter"
                     @focus="showSuggestions = suggestions.length > 0"
                     @blur="hideSuggestions" />
            </div>
            <!-- 搜索建议下拉框 -->
            <div class="search-suggestions" v-show="showSuggestions && suggestions.length > 0">
              <div class="suggestion-item" v-for="item in suggestions" :key="item.id" @mousedown="selectSuggestion(item)">
                <div class="suggestion-icon">
                  <el-icon><Location /></el-icon>
                </div>
                <div class="suggestion-content">
                  <span class="suggestion-name" v-html="highlightKeyword(item.spaceName)"></span>
                  <span class="suggestion-address">{{ item.address }}</span>
                </div>
                <div class="suggestion-price">¥{{ item.pricePerHour }}/时</div>
              </div>
            </div>
          </div>
          <button class="search-btn" @click="handleSearchEnter">
            <el-icon><Search /></el-icon>
            搜索车位
          </button>
        </div>
        <div class="hero-stats">
          <div class="stat-item">
            <span class="stat-num">10,000+</span>
            <span class="stat-label">可用车位</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">50,000+</span>
            <span class="stat-label">注册用户</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">99.9%</span>
            <span class="stat-label">满意度</span>
          </div>
        </div>
      </div>
      <div class="hero-visual">
        <div class="floating-card card-1">
          <div class="card-icon">📍</div>
          <div class="card-text">实时定位</div>
        </div>
        <div class="floating-card card-2">
          <div class="card-icon">⚡</div>
          <div class="card-text">快速预约</div>
        </div>
        <div class="floating-card card-3">
          <div class="card-icon">🔒</div>
          <div class="card-text">安全支付</div>
        </div>
      </div>
    </section>

    <!-- Features Section -->
    <section class="features-section">
      <h2 class="section-title">为什么选择我们</h2>
      <div class="features-grid">
        <div class="feature-card">
          <div class="feature-icon">🎯</div>
          <h3>精准匹配</h3>
          <p>根据您的位置和需求，智能推荐最合适的车位</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">⏱️</div>
          <h3>实时更新</h3>
          <p>车位状态实时同步，避免到达后发现车位已被占用</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">💰</div>
          <h3>透明定价</h3>
          <p>价格公开透明，无隐藏费用，支付前即可了解全部费用</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">🛡️</div>
          <h3>安全保障</h3>
          <p>平台担保交易，车位真实可靠，售后无忧</p>
        </div>
      </div>
    </section>

    <!-- Parking Spaces Section -->
    <section class="spaces-section">
      <div class="section-header">
        <h2 class="section-title">热门车位推荐</h2>
        <div class="filter-tabs">
          <button class="filter-tab active">全部</button>
          <button class="filter-tab">附近</button>
          <button class="filter-tab">最新</button>
          <button class="filter-tab">最热</button>
        </div>
      </div>
      
      <div class="spaces-grid" v-loading="loading">
        <div class="space-card" v-for="space in spaces" :key="space.id" @click="$router.push(`/space/${space.id}`)">
          <div class="space-image">
            <img :src="space.images?.split(',')[0] || 'https://images.unsplash.com/photo-1590674899484-d5640e854abe?w=400'" alt="车位图片" />
            <div class="space-badge" :class="space.available ? 'available' : 'occupied'">
              {{ space.available ? '空闲' : '已占用' }}
            </div>
            <div class="space-price">¥{{ space.pricePerHour }}/时</div>
          </div>
          <div class="space-info">
            <h3>{{ space.spaceName }}</h3>
            <p class="space-address">
              <el-icon><Location /></el-icon>
              {{ space.address }}
            </p>
            <div class="space-meta">
              <div class="space-rating">
                <el-icon><Star /></el-icon>
                <span>4.8</span>
              </div>
              <div class="space-distance">
                <el-icon><Position /></el-icon>
                <span>1.2km</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="load-more" v-if="spaces.length > 0">
        <el-pagination v-model:current-page="pageNum" :page-size="pageSize" :total="total" @current-change="loadSpaces" layout="prev, pager, next" background />
      </div>
      
      <el-empty v-if="!loading && spaces.length === 0" description="暂无可用车位" />
    </section>

    <!-- CTA Section - 仅车位供给方可见 -->
    <section class="cta-section" v-if="user?.role === 1">
      <div class="cta-content">
        <h2>有闲置车位？</h2>
        <p>将您的私家车位共享出来，轻松赚取额外收入</p>
        <router-link to="/publish-space" class="cta-btn">立即发布车位</router-link>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Location, Search, Star, Position } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import request from '../utils/request'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const keyword = ref('')
const spaces = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(8)
const total = ref(0)
const user = ref(null)
const suggestions = ref([])
const showSuggestions = ref(false)
let searchTimer = null

// 南昌市模拟车位数据（用于搜索建议）
const mockSpaces = [
  { id: 1001, spaceName: '红谷滩万达广场停车场', address: '南昌市红谷滩区红谷中大道1568号', pricePerHour: 8, available: true },
  { id: 1002, spaceName: '八一广场地下停车场', address: '南昌市东湖区八一大道376号', pricePerHour: 10, available: true },
  { id: 1003, spaceName: '绿地中央广场停车位', address: '南昌市红谷滩区绿地中央广场B1层', pricePerHour: 6, available: true },
  { id: 1004, spaceName: '南昌西站停车场', address: '南昌市红谷滩区西站大街999号', pricePerHour: 12, available: true },
  { id: 1005, spaceName: '秋水广场地下车库', address: '南昌市红谷滩区赣江中大道', pricePerHour: 5, available: false },
  { id: 1006, spaceName: '滕王阁景区停车场', address: '南昌市东湖区仿古街58号', pricePerHour: 15, available: true },
  { id: 1007, spaceName: '南昌大学前湖校区停车场', address: '南昌市红谷滩区学府大道999号', pricePerHour: 4, available: true },
  { id: 1008, spaceName: '铜锣湾广场停车位', address: '南昌市西湖区中山路380号', pricePerHour: 8, available: false }
]

// 处理搜索输入（防抖）
const handleSearchInput = () => {
  if (searchTimer) clearTimeout(searchTimer)
  
  searchTimer = setTimeout(() => {
    if (keyword.value.trim()) {
      // 模糊匹配车位名称或地址
      suggestions.value = mockSpaces.filter(space => 
        space.spaceName.includes(keyword.value) || space.address.includes(keyword.value)
      ).slice(0, 5) // 最多显示5条
      showSuggestions.value = suggestions.value.length > 0
    } else {
      suggestions.value = []
      showSuggestions.value = false
    }
  }, 200)
}

// 高亮关键词
const highlightKeyword = (text) => {
  if (!keyword.value) return text
  const regex = new RegExp(`(${keyword.value})`, 'gi')
  return text.replace(regex, '<span class="highlight">$1</span>')
}

// 选择建议项 - 直接跳转到车位详情
const selectSuggestion = (item) => {
  showSuggestions.value = false
  keyword.value = item.spaceName
  router.push(`/space/${item.id}`)
}

// 隐藏建议（延迟以便点击生效）
const hideSuggestions = () => {
  setTimeout(() => {
    showSuggestions.value = false
  }, 200)
}

// 按回车搜索 - 如果有匹配结果且只有一个，直接跳转
const handleSearchEnter = () => {
  if (suggestions.value.length === 1) {
    selectSuggestion(suggestions.value[0])
  } else if (suggestions.value.length > 1) {
    // 多个结果时跳转到地图页面搜索
    router.push({ path: '/map', query: { keyword: keyword.value } })
  } else {
    loadSpaces()
  }
}

const loadSpaces = async () => {
  loading.value = true
  try {
    const res = await request.get('/space/search', { 
      params: { keyword: keyword.value, pageNum: pageNum.value, pageSize: pageSize.value } 
    })
    spaces.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    // 如果API失败，使用模拟数据
    if (keyword.value) {
      spaces.value = mockSpaces.filter(s => s.spaceName.includes(keyword.value) || s.address.includes(keyword.value))
    } else {
      spaces.value = mockSpaces
    }
    total.value = spaces.value.length
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  if (route.query.keyword) {
    keyword.value = route.query.keyword
  }
  user.value = await userStore.getInfo()
  loadSpaces()
})
</script>

<style lang="scss" scoped>
.home-page {
  max-width: 1400px;
  margin: 0 auto;
}

// Hero Section
.hero-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 60px 0 80px;
  position: relative;
}

.hero-content {
  flex: 1;
  max-width: 600px;
  
  h1 {
    font-size: 52px;
    font-weight: 800;
    color: #fff;
    line-height: 1.2;
    margin-bottom: 20px;
  }
  
  .gradient-text {
    background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
  }
  
  > p {
    font-size: 18px;
    color: rgba(255, 255, 255, 0.6);
    margin-bottom: 40px;
  }
}

.hero-search {
  display: flex;
  gap: 12px;
  margin-bottom: 48px;
  
  .search-input-wrapper {
    flex: 1;
    position: relative;
  }
  
  .search-input {
    display: flex;
    align-items: center;
    gap: 12px;
    background: rgba(255, 255, 255, 0.05);
    border: 1px solid rgba(0, 212, 255, 0.2);
    border-radius: 16px;
    padding: 16px 24px;
    
    .el-icon {
      font-size: 20px;
      color: #00d4ff;
    }
    
    input {
      flex: 1;
      background: none;
      border: none;
      outline: none;
      color: #fff;
      font-size: 16px;
      
      &::placeholder {
        color: rgba(255, 255, 255, 0.4);
      }
    }
  }
  
  .search-suggestions {
    position: absolute;
    top: calc(100% + 8px);
    left: 0;
    right: 0;
    background: rgba(19, 26, 53, 0.98);
    border: 1px solid rgba(0, 212, 255, 0.3);
    border-radius: 16px;
    overflow: hidden;
    z-index: 1000;
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.5);
    backdrop-filter: blur(20px);
    
    .suggestion-item {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 16px 20px;
      cursor: pointer;
      transition: all 0.2s;
      border-bottom: 1px solid rgba(0, 212, 255, 0.1);
      
      &:last-child {
        border-bottom: none;
      }
      
      &:hover {
        background: rgba(0, 212, 255, 0.1);
      }
      
      .suggestion-icon {
        width: 40px;
        height: 40px;
        background: rgba(0, 212, 255, 0.15);
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
        
        .el-icon {
          font-size: 18px;
          color: #00d4ff;
        }
      }
      
      .suggestion-content {
        flex: 1;
        
        .suggestion-name {
          display: block;
          color: #fff;
          font-size: 15px;
          margin-bottom: 4px;
          
          :deep(.highlight) {
            color: #00d4ff;
            font-weight: 600;
          }
        }
        
        .suggestion-address {
          display: block;
          color: rgba(255, 255, 255, 0.5);
          font-size: 13px;
        }
      }
      
      .suggestion-price {
        color: #00d4ff;
        font-weight: 600;
        font-size: 14px;
      }
    }
  }
  
  .search-btn {
    display: flex;
    align-items: center;
    gap: 8px;
    background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
    border: none;
    border-radius: 16px;
    padding: 16px 32px;
    color: #fff;
    font-size: 16px;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 10px 30px rgba(0, 212, 255, 0.4);
    }
  }
}

.hero-stats {
  display: flex;
  gap: 48px;
  
  .stat-item {
    display: flex;
    flex-direction: column;
    
    .stat-num {
      font-size: 32px;
      font-weight: 700;
      color: #00d4ff;
    }
    
    .stat-label {
      font-size: 14px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.hero-visual {
  position: relative;
  width: 400px;
  height: 400px;
}

.floating-card {
  position: absolute;
  background: rgba(19, 26, 53, 0.9);
  border: 1px solid rgba(0, 212, 255, 0.3);
  border-radius: 16px;
  padding: 20px 28px;
  display: flex;
  align-items: center;
  gap: 12px;
  backdrop-filter: blur(10px);
  animation: float 3s ease-in-out infinite;
  
  .card-icon {
    font-size: 28px;
  }
  
  .card-text {
    color: #fff;
    font-weight: 600;
  }
  
  &.card-1 {
    top: 20%;
    left: 10%;
    animation-delay: 0s;
  }
  
  &.card-2 {
    top: 50%;
    right: 5%;
    animation-delay: 1s;
  }
  
  &.card-3 {
    bottom: 15%;
    left: 20%;
    animation-delay: 2s;
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-15px); }
}

// Features Section
.features-section {
  padding: 80px 0;
}

.section-title {
  font-size: 36px;
  font-weight: 700;
  color: #fff;
  text-align: center;
  margin-bottom: 48px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.feature-card {
  background: rgba(19, 26, 53, 0.6);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 32px;
  text-align: center;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-8px);
    border-color: rgba(0, 212, 255, 0.4);
    box-shadow: 0 20px 40px rgba(0, 212, 255, 0.1);
  }
  
  .feature-icon {
    font-size: 48px;
    margin-bottom: 20px;
  }
  
  h3 {
    font-size: 20px;
    color: #fff;
    margin-bottom: 12px;
  }
  
  p {
    font-size: 14px;
    color: rgba(255, 255, 255, 0.5);
    line-height: 1.6;
  }
}

// Spaces Section
.spaces-section {
  padding: 60px 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  
  .section-title {
    margin-bottom: 0;
    text-align: left;
  }
}

.filter-tabs {
  display: flex;
  gap: 8px;
  
  .filter-tab {
    padding: 10px 20px;
    border-radius: 10px;
    border: 1px solid rgba(0, 212, 255, 0.2);
    background: transparent;
    color: rgba(255, 255, 255, 0.6);
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover, &.active {
      background: rgba(0, 212, 255, 0.15);
      border-color: #00d4ff;
      color: #00d4ff;
    }
  }
}

.spaces-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  min-height: 200px;
}

.space-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-8px);
    border-color: rgba(0, 212, 255, 0.4);
    box-shadow: 0 20px 40px rgba(0, 212, 255, 0.15);
    
    .space-image img {
      transform: scale(1.1);
    }
  }
}

.space-image {
  position: relative;
  height: 180px;
  overflow: hidden;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.5s;
  }
  
  .space-badge {
    position: absolute;
    top: 12px;
    left: 12px;
    padding: 6px 14px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 600;
    
    &.available {
      background: rgba(16, 185, 129, 0.9);
      color: #fff;
    }
    
    &.occupied {
      background: rgba(239, 68, 68, 0.9);
      color: #fff;
    }
  }
  
  .space-price {
    position: absolute;
    bottom: 12px;
    right: 12px;
    background: rgba(0, 0, 0, 0.7);
    padding: 6px 12px;
    border-radius: 8px;
    color: #00d4ff;
    font-weight: 700;
    font-size: 14px;
  }
}

.space-info {
  padding: 20px;
  
  h3 {
    font-size: 16px;
    color: #fff;
    margin-bottom: 8px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
  
  .space-address {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    color: rgba(255, 255, 255, 0.5);
    margin-bottom: 12px;
    
    .el-icon {
      color: #00d4ff;
    }
  }
  
  .space-meta {
    display: flex;
    justify-content: space-between;
    
    .space-rating, .space-distance {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 13px;
      color: rgba(255, 255, 255, 0.6);
      
      .el-icon {
        color: #f59e0b;
      }
    }
    
    .space-distance .el-icon {
      color: #00d4ff;
    }
  }
}

.load-more {
  display: flex;
  justify-content: center;
  margin-top: 40px;
  
  :deep(.el-pagination) {
    --el-pagination-bg-color: transparent;
    --el-pagination-button-bg-color: rgba(0, 212, 255, 0.1);
    --el-pagination-hover-color: #00d4ff;
    
    .el-pager li {
      background: rgba(0, 212, 255, 0.1);
      color: rgba(255, 255, 255, 0.7);
      
      &.is-active {
        background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
        color: #fff;
      }
    }
    
    .btn-prev, .btn-next {
      background: rgba(0, 212, 255, 0.1);
      color: rgba(255, 255, 255, 0.7);
    }
  }
}

// CTA Section
.cta-section {
  padding: 80px 0;
}

.cta-content {
  background: linear-gradient(135deg, rgba(0, 212, 255, 0.2) 0%, rgba(124, 58, 237, 0.2) 100%);
  border: 1px solid rgba(0, 212, 255, 0.3);
  border-radius: 24px;
  padding: 60px;
  text-align: center;
  
  h2 {
    font-size: 36px;
    color: #fff;
    margin-bottom: 16px;
  }
  
  p {
    font-size: 18px;
    color: rgba(255, 255, 255, 0.6);
    margin-bottom: 32px;
  }
  
  .cta-btn {
    display: inline-block;
    background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
    padding: 16px 48px;
    border-radius: 14px;
    color: #fff;
    font-size: 18px;
    font-weight: 600;
    text-decoration: none;
    transition: all 0.3s;
    
    &:hover {
      transform: translateY(-3px);
      box-shadow: 0 15px 40px rgba(0, 212, 255, 0.4);
    }
  }
}
</style>
