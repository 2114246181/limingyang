<template>
  <div class="map-page">
    <div class="map-sidebar">
      <div class="sidebar-header">
        <h2>附近车位</h2>
        <p>共找到 {{ spaces.length }} 个可用车位</p>
      </div>
      
      <div class="search-filters">
        <div class="search-input">
          <el-icon><Search /></el-icon>
          <input type="text" v-model="keyword" placeholder="搜索地址..." @keyup.enter="searchAddress" />
        </div>
        <div class="filter-row">
          <el-select v-model="priceRange" placeholder="价格区间" size="small">
            <el-option label="全部价格" value="" />
            <el-option label="¥0-5/时" value="0-5" />
            <el-option label="¥5-10/时" value="5-10" />
            <el-option label="¥10+/时" value="10+" />
          </el-select>
          <el-select v-model="sortBy" placeholder="排序" size="small">
            <el-option label="距离最近" value="distance" />
            <el-option label="价格最低" value="price" />
            <el-option label="评分最高" value="rating" />
          </el-select>
        </div>
      </div>
      
      <div class="space-list">
        <div class="space-item" v-for="space in spaces" :key="space.id" 
             :class="{ active: selectedSpace?.id === space.id }"
             @click="selectSpace(space)">
          <div class="space-image">
            <img :src="space.images?.split(',')[0] || 'https://images.unsplash.com/photo-1590674899484-d5640e854abe?w=200'" alt="" />
          </div>
          <div class="space-info">
            <h4>{{ space.spaceName }}</h4>
            <p class="address">{{ space.address }}</p>
            <div class="space-meta">
              <span class="price">¥{{ space.pricePerHour }}/时</span>
              <span class="distance" v-if="space.distance">{{ formatDistance(space.distance) }}</span>
            </div>
          </div>
          <div class="space-status" :class="space.available ? 'available' : 'occupied'">
            {{ space.available ? '空闲' : '占用' }}
          </div>
        </div>
        <el-empty v-if="spaces.length === 0" description="暂无车位" />
      </div>
    </div>
    
    <div class="map-container">
      <!-- 高德地图容器 -->
      <div id="amap-container" ref="mapContainer"></div>
      
      <!-- 地图控件 -->
      <div class="map-controls">
        <button class="control-btn" @click="zoomIn"><el-icon><Plus /></el-icon></button>
        <button class="control-btn" @click="zoomOut"><el-icon><Minus /></el-icon></button>
        <button class="control-btn" @click="locateMe"><el-icon><Aim /></el-icon></button>
      </div>
      
      <!-- 车位详情面板 -->
      <div class="space-detail-panel" v-if="selectedSpace">
        <div class="panel-header">
          <h3>{{ selectedSpace.spaceName }}</h3>
          <button class="close-btn" @click="selectedSpace = null">
            <el-icon><Close /></el-icon>
          </button>
        </div>
        <div class="panel-content">
          <div class="detail-image">
            <img :src="selectedSpace.images?.split(',')[0] || 'https://images.unsplash.com/photo-1590674899484-d5640e854abe?w=400'" alt="" />
          </div>
          <div class="detail-info">
            <p class="address"><el-icon><Location /></el-icon>{{ selectedSpace.address }}</p>
            <div class="detail-stats">
              <div class="stat">
                <span class="label">价格</span>
                <span class="value">¥{{ selectedSpace.pricePerHour }}/时</span>
              </div>
              <div class="stat">
                <span class="label">评分</span>
                <span class="value">4.8 ⭐</span>
              </div>
              <div class="stat" v-if="selectedSpace.distance">
                <span class="label">距离</span>
                <span class="value">{{ formatDistance(selectedSpace.distance) }}</span>
              </div>
            </div>
            <p class="description">{{ selectedSpace.description || '暂无描述' }}</p>
          </div>
          <div class="panel-actions">
            <button class="action-btn secondary" @click="navigateTo(selectedSpace)">
              <el-icon><Position /></el-icon>路线规划
            </button>
            <button class="action-btn secondary" @click="openAmapNavigation(selectedSpace)">
              <el-icon><Guide /></el-icon>高德导航
            </button>
            <button class="action-btn primary" @click="$router.push(`/space/${selectedSpace.id}`)">
              立即预约
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { Search, Plus, Minus, Aim, Close, Location, Position, Guide } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const keyword = ref('')
const priceRange = ref('')
const sortBy = ref('distance')
const spaces = ref([])
const selectedSpace = ref(null)
const mapContainer = ref(null)

let map = null
let markers = []
let currentLocationMarker = null
let currentPosition = null
let drivingRoute = null // 驾车路线规划

// 初始化地图
const initMap = () => {
  if (!window.AMap) {
    console.error('高德地图API未加载')
    return
  }
  
  map = new AMap.Map('amap-container', {
    zoom: 14,
    center: [115.858198, 28.682892], // 默认南昌
    mapStyle: 'amap://styles/dark', // 暗色主题
    viewMode: '2D'
  })
  
  // 定位当前位置
  locateMe()
}

// 定位当前位置
const locateMe = () => {
  if (!map) return
  
  const geolocation = new AMap.Geolocation({
    enableHighAccuracy: true,
    timeout: 10000,
    buttonPosition: 'RB',
    showButton: false,
    showMarker: false,
    showCircle: false
  })
  
  geolocation.getCurrentPosition((status, result) => {
    if (status === 'complete') {
      currentPosition = [result.position.lng, result.position.lat]
      map.setCenter(currentPosition)
      
      // 添加当前位置标记
      if (currentLocationMarker) {
        map.remove(currentLocationMarker)
      }
      
      currentLocationMarker = new AMap.Marker({
        position: currentPosition,
        content: `<div class="current-location-marker">
          <div class="pulse"></div>
          <div class="dot"></div>
        </div>`,
        offset: new AMap.Pixel(-15, -15)
      })
      map.add(currentLocationMarker)
      
      // 加载附近车位
      loadSpaces()
      ElMessage.success('定位成功')
    } else {
      ElMessage.warning('定位失败，使用默认位置')
      loadSpaces()
    }
  })
}

// 搜索地址
const searchAddress = () => {
  if (!keyword.value.trim() || !map) return
  
  const geocoder = new AMap.Geocoder()
  geocoder.getLocation(keyword.value, (status, result) => {
    if (status === 'complete' && result.geocodes.length) {
      const location = result.geocodes[0].location
      currentPosition = [location.lng, location.lat]
      map.setCenter(currentPosition)
      map.setZoom(15)
      loadSpaces()
    } else {
      ElMessage.warning('未找到该地址')
    }
  })
}

// 模拟车位数据（围绕定位点生成，带固定偏移量）
const generateMockSpaces = (center) => {
  // 8个车位的固定偏移量（相对于中心点）
  const offsets = [
    { lng: 0.008, lat: 0.006 },   // 东北方向 ~800m
    { lng: 0.012, lat: 0.002 },   // 东方向 ~1.2km
    { lng: 0.005, lat: -0.008 },  // 东南方向 ~900m
    { lng: -0.003, lat: -0.012 }, // 南方向 ~1.2km
    { lng: -0.010, lat: -0.004 }, // 西南方向 ~1km
    { lng: -0.014, lat: 0.003 },  // 西方向 ~1.4km
    { lng: -0.006, lat: 0.010 },  // 西北方向 ~1.1km
    { lng: 0.002, lat: 0.014 }    // 北方向 ~1.4km
  ]
  
  const mockSpaces = [
    { id: 1001, spaceName: '红谷滩万达广场停车场', address: '南昌市红谷滩区红谷中大道1568号', pricePerHour: 8, available: true, description: '万达广场地下B1层，车位宽敞', rating: 4.9 },
    { id: 1002, spaceName: '八一广场地下停车场', address: '南昌市东湖区八一大道376号', pricePerHour: 10, available: true, description: '市中心位置，交通便利', rating: 4.8 },
    { id: 1003, spaceName: '绿地中央广场停车位', address: '南昌市红谷滩区绿地中央广场B1层', pricePerHour: 6, available: false, description: '靠近写字楼，适合上班族', rating: 4.7 },
    { id: 1004, spaceName: '南昌西站停车场', address: '南昌市红谷滩区西站大街999号', pricePerHour: 12, available: true, description: '高铁站停车场，24小时营业', rating: 4.6 },
    { id: 1005, spaceName: '秋水广场地下车库', address: '南昌市红谷滩区赣江中大道', pricePerHour: 5, available: true, description: '靠近赣江边，环境优美', rating: 4.8 },
    { id: 1006, spaceName: '滕王阁景区停车场', address: '南昌市东湖区仿古街58号', pricePerHour: 15, available: true, description: '景区停车场，步行5分钟到景区', rating: 4.5 },
    { id: 1007, spaceName: '南昌大学前湖校区停车场', address: '南昌市红谷滩区学府大道999号', pricePerHour: 4, available: false, description: '校区停车场，价格实惠', rating: 4.9 },
    { id: 1008, spaceName: '铜锣湾广场停车位', address: '南昌市西湖区中山路380号', pricePerHour: 8, available: true, description: '老城区商业中心，购物便利', rating: 4.7 }
  ]
  
  // 为每个车位生成围绕中心点的坐标
  return mockSpaces.map((space, index) => {
    const offset = offsets[index]
    const lng = center[0] + offset.lng
    const lat = center[1] + offset.lat
    return {
      ...space,
      location: `${lng.toFixed(6)},${lat.toFixed(6)}`,
      images: `https://images.unsplash.com/photo-1590674899484-d5640e854abe?w=400&random=${space.id}`
    }
  })
}

// 加载车位数据
const loadSpaces = async () => {
  const center = currentPosition || [115.858198, 28.682892] // 南昌
  
  try {
    const res = await request.get('/space/search', { 
      params: { keyword: keyword.value, pageNum: 1, pageSize: 50 } 
    })
    let data = res.data?.records || []
    
    // 如果后端没有数据，使用模拟数据
    if (data.length === 0) {
      data = generateMockSpaces(center)
    }
    
    spaces.value = data
    
    // 计算距离并排序
    if (currentPosition && window.AMap) {
      spaces.value = spaces.value.map(space => {
        if (space.location) {
          const [lng, lat] = space.location.split(',').map(Number)
          space.distance = AMap.GeometryUtil.distance(currentPosition, [lng, lat])
        }
        return space
      }).sort((a, b) => (a.distance || Infinity) - (b.distance || Infinity))
    }
    
    // 添加车位标记
    addMarkers()
  } catch (e) {
    console.error('加载车位失败，使用模拟数据', e)
    // 请求失败时也使用模拟数据
    spaces.value = generateMockSpaces(center)
    if (currentPosition && window.AMap) {
      spaces.value = spaces.value.map(space => {
        if (space.location) {
          const [lng, lat] = space.location.split(',').map(Number)
          space.distance = AMap.GeometryUtil.distance(currentPosition, [lng, lat])
        }
        return space
      }).sort((a, b) => (a.distance || Infinity) - (b.distance || Infinity))
    }
    addMarkers()
  }
}

// 添加车位标记
const addMarkers = () => {
  if (!map) return
  
  // 清除旧标记
  markers.forEach(m => map.remove(m))
  markers = []
  
  spaces.value.forEach((space) => {
    let position
    if (space.location) {
      const [lng, lat] = space.location.split(',').map(Number)
      position = [lng, lat]
    } else {
      return // 没有位置信息则跳过
    }
    
    const marker = new AMap.Marker({
      position: position,
      content: `<div class="space-marker ${space.available ? 'available' : 'occupied'} ${selectedSpace.value?.id === space.id ? 'active' : ''}">
        <div class="marker-price">¥${space.pricePerHour}</div>
        <div class="marker-arrow"></div>
      </div>`,
      offset: new AMap.Pixel(-30, -50),
      extData: space
    })
    
    marker.on('click', () => selectSpace(space))
    map.add(marker)
    markers.push(marker)
  })
  
  // 自适应显示所有标记（包含当前位置）
  if (markers.length > 0 && currentLocationMarker) {
    map.setFitView([...markers, currentLocationMarker], false, [100, 100, 100, 150])
  } else if (markers.length > 0) {
    map.setFitView(markers, false, [100, 100, 100, 100])
  }
}

// 选择车位
const selectSpace = (space) => {
  selectedSpace.value = space
  
  // 清除之前的路线
  clearRoute()
  
  // 更新标记样式
  markers.forEach(m => {
    const data = m.getExtData()
    const isActive = data.id === space.id
    m.setContent(`<div class="space-marker ${data.available ? 'available' : 'occupied'} ${isActive ? 'active' : ''}">
      <div class="marker-price">¥${data.pricePerHour}</div>
      <div class="marker-arrow"></div>
    </div>`)
  })
  
  // 移动地图中心
  if (space.location) {
    const [lng, lat] = space.location.split(',').map(Number)
    map.setCenter([lng, lat])
    map.setZoom(15)
  }
}

// 导航到车位
const navigateTo = (space) => {
  if (!space.location && !space.address) {
    ElMessage.warning('暂无位置信息')
    return
  }
  
  if (!currentPosition) {
    ElMessage.warning('请先获取当前位置')
    return
  }
  
  const [lng, lat] = space.location.split(',').map(Number)
  
  // 清除之前的路线
  if (drivingRoute) {
    drivingRoute.clear()
  }
  
  // 创建驾车路线规划
  AMap.plugin('AMap.Driving', () => {
    drivingRoute = new AMap.Driving({
      map: map,
      policy: AMap.DrivingPolicy.LEAST_TIME, // 最快路线
      showTraffic: true, // 显示实时路况
      autoFitView: true
    })
    
    // 规划路线
    drivingRoute.search(
      new AMap.LngLat(currentPosition[0], currentPosition[1]),
      new AMap.LngLat(lng, lat),
      (status, result) => {
        if (status === 'complete') {
          const route = result.routes[0]
          const distance = (route.distance / 1000).toFixed(1)
          const time = Math.ceil(route.time / 60)
          ElMessage.success(`路线规划成功！距离${distance}公里，预计${time}分钟`)
        } else {
          // 如果路线规划失败，直接打开高德导航
          openAmapNavigation(space)
        }
      }
    )
  })
}

// 打开高德地图导航
const openAmapNavigation = (space) => {
  let url
  if (space.location) {
    const [lng, lat] = space.location.split(',')
    url = `https://uri.amap.com/navigation?to=${lng},${lat},${encodeURIComponent(space.spaceName)}&mode=car&coordinate=gaode`
  } else {
    url = `https://uri.amap.com/navigation?to=${encodeURIComponent(space.address)}&mode=car`
  }
  window.open(url, '_blank')
}

// 清除路线
const clearRoute = () => {
  if (drivingRoute) {
    drivingRoute.clear()
    drivingRoute = null
  }
}

// 格式化距离
const formatDistance = (distance) => {
  if (distance < 1000) {
    return Math.round(distance) + 'm'
  }
  return (distance / 1000).toFixed(1) + 'km'
}

// 缩放控制
const zoomIn = () => map?.zoomIn()
const zoomOut = () => map?.zoomOut()

onMounted(() => {
  initMap()
})

onUnmounted(() => {
  if (map) {
    map.destroy()
  }
})
</script>

<style lang="scss" scoped>
.map-page {
  display: flex;
  height: calc(100vh - 136px);
  margin: -32px -40px;
  background: #0a0e27;
}

.map-sidebar {
  width: 400px;
  background: rgba(19, 26, 53, 0.95);
  border-right: 1px solid rgba(0, 212, 255, 0.1);
  display: flex;
  flex-direction: column;
  z-index: 10;
}

.sidebar-header {
  padding: 24px;
  border-bottom: 1px solid rgba(0, 212, 255, 0.1);
  
  h2 { font-size: 20px; color: #fff; margin-bottom: 4px; }
  p { color: rgba(255, 255, 255, 0.5); font-size: 14px; }
}

.search-filters {
  padding: 20px;
  border-bottom: 1px solid rgba(0, 212, 255, 0.1);
  
  .search-input {
    display: flex;
    align-items: center;
    gap: 10px;
    background: rgba(255, 255, 255, 0.05);
    border: 1px solid rgba(0, 212, 255, 0.2);
    border-radius: 12px;
    padding: 12px 16px;
    margin-bottom: 12px;
    
    .el-icon { color: rgba(255, 255, 255, 0.4); }
    
    input {
      flex: 1;
      background: none;
      border: none;
      outline: none;
      color: #fff;
      &::placeholder { color: rgba(255, 255, 255, 0.3); }
    }
  }
  
  .filter-row {
    display: flex;
    gap: 12px;
    
    :deep(.el-select) {
      flex: 1;
      .el-input__wrapper {
        background: rgba(255, 255, 255, 0.05);
        border: 1px solid rgba(0, 212, 255, 0.2);
        box-shadow: none;
      }
      .el-input__inner { color: #fff; }
    }
  }
}

.space-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.space-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: rgba(0, 212, 255, 0.05);
  border: 1px solid rgba(0, 212, 255, 0.1);
  border-radius: 16px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover, &.active {
    border-color: #00d4ff;
    background: rgba(0, 212, 255, 0.1);
  }
  
  .space-image {
    width: 80px; height: 80px;
    border-radius: 12px;
    overflow: hidden;
    img { width: 100%; height: 100%; object-fit: cover; }
  }
  
  .space-info {
    flex: 1;
    h4 { color: #fff; font-size: 15px; margin-bottom: 4px; }
    .address { color: rgba(255, 255, 255, 0.5); font-size: 13px; margin-bottom: 8px; }
    .space-meta {
      display: flex; gap: 16px;
      .price { color: #00d4ff; font-weight: 600; }
      .distance { color: rgba(255, 255, 255, 0.5); font-size: 13px; }
    }
  }
  
  .space-status {
    padding: 4px 10px;
    border-radius: 6px;
    font-size: 12px;
    font-weight: 600;
    height: fit-content;
    &.available { background: rgba(16, 185, 129, 0.2); color: #10b981; }
    &.occupied { background: rgba(239, 68, 68, 0.2); color: #ef4444; }
  }
}

.map-container {
  flex: 1;
  position: relative;
}

#amap-container {
  width: 100%;
  height: 100%;
}

.map-controls {
  position: absolute;
  right: 20px;
  bottom: 100px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  z-index: 100;
  
  .control-btn {
    width: 44px; height: 44px;
    background: rgba(19, 26, 53, 0.9);
    border: 1px solid rgba(0, 212, 255, 0.2);
    border-radius: 12px;
    color: #fff;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.3s;
    
    &:hover {
      background: rgba(0, 212, 255, 0.2);
      border-color: #00d4ff;
    }
  }
}

.space-detail-panel {
  position: absolute;
  bottom: 20px;
  left: 20px;
  right: 20px;
  background: rgba(19, 26, 53, 0.95);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 20px;
  backdrop-filter: blur(20px);
  overflow: hidden;
  z-index: 100;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(0, 212, 255, 0.1);
  
  h3 { color: #fff; font-size: 18px; }
  
  .close-btn {
    width: 32px; height: 32px;
    background: rgba(255, 255, 255, 0.1);
    border: none;
    border-radius: 8px;
    color: #fff;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    &:hover { background: rgba(255, 255, 255, 0.2); }
  }
}

.panel-content {
  display: flex;
  gap: 24px;
  padding: 24px;
  
  .detail-image {
    width: 200px; height: 140px;
    border-radius: 12px;
    overflow: hidden;
    img { width: 100%; height: 100%; object-fit: cover; }
  }
  
  .detail-info {
    flex: 1;
    
    .address {
      display: flex;
      align-items: center;
      gap: 6px;
      color: rgba(255, 255, 255, 0.6);
      font-size: 14px;
      margin-bottom: 16px;
      .el-icon { color: #00d4ff; }
    }
    
    .detail-stats {
      display: flex;
      gap: 32px;
      margin-bottom: 16px;
      
      .stat {
        .label { display: block; color: rgba(255, 255, 255, 0.5); font-size: 12px; margin-bottom: 4px; }
        .value { color: #fff; font-weight: 600; }
      }
    }
    
    .description { color: rgba(255, 255, 255, 0.5); font-size: 14px; line-height: 1.6; }
  }
  
  .panel-actions {
    display: flex;
    flex-direction: column;
    gap: 10px;
    min-width: 140px;
    
    .action-btn {
      padding: 12px 20px;
      border-radius: 12px;
      font-size: 14px;
      font-weight: 600;
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 6px;
      transition: all 0.3s;
      white-space: nowrap;
      
      &.primary {
        background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
        border: none;
        color: #fff;
        &:hover { transform: translateY(-2px); box-shadow: 0 10px 20px rgba(0, 212, 255, 0.3); }
      }
      
      &.secondary {
        background: transparent;
        border: 1px solid rgba(0, 212, 255, 0.3);
        color: #00d4ff;
        &:hover { background: rgba(0, 212, 255, 0.1); }
      }
    }
  }
}

// 全局标记样式
:global(.space-marker) {
  background: rgba(19, 26, 53, 0.95);
  border: 2px solid #00d4ff;
  border-radius: 8px;
  padding: 6px 12px;
  position: relative;
  transition: all 0.3s;
  
  &.available { border-color: #10b981; }
  &.occupied { border-color: #ef4444; }
  
  &.active {
    transform: scale(1.2);
    z-index: 100;
    border-color: #00d4ff;
    box-shadow: 0 4px 20px rgba(0, 212, 255, 0.5);
  }
  
  .marker-price {
    color: #fff;
    font-size: 13px;
    font-weight: 600;
    white-space: nowrap;
  }
  
  .marker-arrow {
    position: absolute;
    bottom: -8px;
    left: 50%;
    transform: translateX(-50%);
    width: 0;
    height: 0;
    border-left: 8px solid transparent;
    border-right: 8px solid transparent;
    border-top: 8px solid #00d4ff;
  }
  
  &.available .marker-arrow { border-top-color: #10b981; }
  &.occupied .marker-arrow { border-top-color: #ef4444; }
  &.active .marker-arrow { border-top-color: #00d4ff; }
}

:global(.current-location-marker) {
  position: relative;
  width: 30px;
  height: 30px;
  
  .pulse {
    position: absolute;
    width: 30px;
    height: 30px;
    background: rgba(0, 212, 255, 0.3);
    border-radius: 50%;
    animation: pulse 2s infinite;
  }
  
  .dot {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    width: 14px;
    height: 14px;
    background: #00d4ff;
    border: 3px solid #fff;
    border-radius: 50%;
    box-shadow: 0 2px 10px rgba(0, 212, 255, 0.5);
  }
}

@keyframes pulse {
  0% { transform: scale(0.5); opacity: 1; }
  100% { transform: scale(2); opacity: 0; }
}
</style>
