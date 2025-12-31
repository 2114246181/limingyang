<template>
  <div class="my-spaces-page">
    <div class="page-header">
      <div class="header-left">
        <h1>我的车位</h1>
        <p>管理您发布的车位信息</p>
      </div>
      <el-button type="primary" @click="showAddDialog = true">
        <el-icon><Plus /></el-icon> 发布车位
      </el-button>
    </div>

    <!-- Stats Overview -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #00d4ff 0%, #0099cc 100%)">
          <el-icon><Grid /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.total }}</span>
          <span class="stat-label">总车位数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #10b981 0%, #059669 100%)">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.available }}</span>
          <span class="stat-label">可预约</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%)">
          <el-icon><Timer /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.renting }}</span>
          <span class="stat-label">出租中</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #7c3aed 0%, #5b21b6 100%)">
          <el-icon><TrendCharts /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">¥{{ stats.monthIncome }}</span>
          <span class="stat-label">本月收入</span>
        </div>
      </div>
    </div>

    <!-- Filter & Search -->
    <div class="filter-bar">
      <div class="filter-tabs">
        <button v-for="tab in tabs" :key="tab.value" class="tab-btn" :class="{ active: activeTab === tab.value }" @click="activeTab = tab.value">
          {{ tab.label }}
        </button>
      </div>
      <el-input v-model="searchKeyword" placeholder="搜索车位" prefix-icon="Search" style="width: 240px" />
    </div>

    <!-- Space List -->
    <div class="space-grid">
      <div class="space-card" v-for="space in filteredSpaces" :key="space.id">
        <div class="space-image">
          <img :src="space.image || 'https://picsum.photos/400/250?random=' + space.id" alt="space" />
          <div class="space-status" :class="getStatusClass(space.status)">
            {{ getStatusText(space.status) }}
          </div>
          <div class="space-actions">
            <el-button circle @click="handleEdit(space)"><el-icon><Edit /></el-icon></el-button>
            <el-button circle @click="handleToggle(space)">
              <el-icon><component :is="space.status === 1 ? 'VideoPause' : 'VideoPlay'" /></el-icon>
            </el-button>
            <el-button circle type="danger" @click="handleDelete(space)"><el-icon><Delete /></el-icon></el-button>
          </div>
        </div>
        <div class="space-content">
          <h3>{{ space.title }}</h3>
          <p class="address"><el-icon><Location /></el-icon> {{ space.address }}</p>
          <div class="space-meta">
            <span class="price">¥{{ space.price }}<small>/小时</small></span>
            <span class="time"><el-icon><Clock /></el-icon> {{ space.availableTime }}</span>
          </div>
          <div class="space-stats">
            <div class="stat">
              <span class="value">{{ space.orderCount }}</span>
              <span class="label">订单数</span>
            </div>
            <div class="stat">
              <span class="value">{{ space.rating }}</span>
              <span class="label">评分</span>
            </div>
            <div class="stat">
              <span class="value">¥{{ space.totalIncome }}</span>
              <span class="label">总收入</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Add/Edit Dialog -->
    <el-dialog v-model="showAddDialog" :title="editingSpace ? '编辑车位' : '发布车位'" width="800px" class="space-dialog" :close-on-click-modal="false">
      <el-form :model="spaceForm" :rules="formRules" ref="formRef" label-position="top">
        <el-form-item label="车位名称" prop="title">
          <el-input v-model="spaceForm.title" placeholder="请输入车位名称，如：阳光花园A区地下停车位" maxlength="50" show-word-limit />
        </el-form-item>
        
        <div class="form-row">
          <el-form-item label="所在地区" style="flex: 1" prop="region">
            <el-cascader v-model="spaceForm.region" :options="regionOptions" placeholder="选择地区" style="width: 100%" />
          </el-form-item>
          <el-form-item label="详细地址" style="flex: 2" prop="address">
            <el-input v-model="spaceForm.address" placeholder="请输入详细地址">
              <template #append>
                <el-button @click="showMapPicker = true"><el-icon><Location /></el-icon> 地图选点</el-button>
              </template>
            </el-input>
          </el-form-item>
        </div>
        
        <div class="form-row">
          <el-form-item label="车位类型" style="flex: 1" prop="type">
            <el-select v-model="spaceForm.type" placeholder="选择类型" style="width: 100%">
              <el-option label="标准车位" value="standard" />
              <el-option label="大型车位" value="large" />
              <el-option label="新能源车位(带充电)" value="ev" />
              <el-option label="机械车位" value="mechanical" />
            </el-select>
          </el-form-item>
          <el-form-item label="收费标准 (元/小时)" style="flex: 1" prop="price">
            <el-input-number v-model="spaceForm.price" :min="1" :max="100" :precision="1" style="width: 100%" />
          </el-form-item>
        </div>
        
        <div class="form-row">
          <el-form-item label="可用开始时间" style="flex: 1" prop="startTime">
            <el-time-select v-model="spaceForm.startTime" start="00:00" step="00:30" end="23:30" placeholder="开始时间" style="width: 100%" />
          </el-form-item>
          <el-form-item label="可用结束时间" style="flex: 1" prop="endTime">
            <el-time-select v-model="spaceForm.endTime" start="00:00" step="00:30" end="23:30" placeholder="结束时间" style="width: 100%" />
          </el-form-item>
          <el-form-item label="可用日期" style="flex: 1">
            <el-select v-model="spaceForm.availableDays" multiple placeholder="选择可用日期" style="width: 100%">
              <el-option label="周一" :value="1" />
              <el-option label="周二" :value="2" />
              <el-option label="周三" :value="3" />
              <el-option label="周四" :value="4" />
              <el-option label="周五" :value="5" />
              <el-option label="周六" :value="6" />
              <el-option label="周日" :value="7" />
            </el-select>
          </el-form-item>
        </div>
        
        <el-form-item label="车位图片" prop="images">
          <div class="upload-container">
            <div class="upload-list">
              <div class="upload-item" v-for="(img, index) in spaceForm.images" :key="index">
                <img :src="img" alt="车位图片" />
                <div class="upload-item-actions">
                  <el-icon @click="previewImage(img)"><ZoomIn /></el-icon>
                  <el-icon @click="removeImage(index)"><Delete /></el-icon>
                </div>
                <span class="cover-tag" v-if="index === 0">封面</span>
              </div>
              <div class="upload-area" @click="triggerUpload" v-if="spaceForm.images.length < 6">
                <el-icon><Plus /></el-icon>
                <span>上传图片</span>
                <span class="upload-tip">{{ spaceForm.images.length }}/6</span>
              </div>
            </div>
            <input type="file" ref="fileInput" accept="image/*" multiple @change="handleFileChange" style="display: none" />
            <p class="upload-hint">支持 JPG、PNG 格式，单张不超过 5MB，最多上传 6 张</p>
          </div>
        </el-form-item>
        
        <el-form-item label="车位描述" prop="description">
          <el-input v-model="spaceForm.description" type="textarea" :rows="4" placeholder="描述您的车位特点，如：位置好找、有监控、靠近电梯等..." maxlength="500" show-word-limit />
        </el-form-item>
        
        <el-form-item label="配套设施">
          <div class="facility-tags">
            <el-checkbox-group v-model="spaceForm.facilities">
              <el-checkbox label="监控" />
              <el-checkbox label="照明" />
              <el-checkbox label="充电桩" />
              <el-checkbox label="洗车" />
              <el-checkbox label="安保" />
              <el-checkbox label="遮阳棚" />
              <el-checkbox label="地锁" />
              <el-checkbox label="无障碍" />
            </el-checkbox-group>
          </div>
        </el-form-item>
        
        <el-form-item label="联系方式">
          <div class="form-row">
            <el-input v-model="spaceForm.contactName" placeholder="联系人姓名" style="flex: 1" />
            <el-input v-model="spaceForm.contactPhone" placeholder="联系电话" style="flex: 1" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ editingSpace ? '保存修改' : '提交审核' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- Map Picker Dialog -->
    <el-dialog v-model="showMapPicker" title="地图选点" width="700px" class="map-dialog">
      <div class="map-picker-container">
        <div class="map-search">
          <el-input v-model="mapSearchKeyword" placeholder="搜索地址" @keyup.enter="searchMapAddress">
            <template #append>
              <el-button @click="searchMapAddress"><el-icon><Search /></el-icon></el-button>
            </template>
          </el-input>
        </div>
        <div id="map-picker" class="map-picker"></div>
        <div class="selected-location" v-if="selectedLocation">
          <el-icon><Location /></el-icon>
          <span>{{ selectedLocation.address }}</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="showMapPicker = false">取消</el-button>
        <el-button type="primary" @click="confirmLocation" :disabled="!selectedLocation">确认位置</el-button>
      </template>
    </el-dialog>

    <!-- Image Preview -->
    <el-image-viewer v-if="showImagePreview" :url-list="[previewImageUrl]" @close="showImagePreview = false" />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Grid, CircleCheck, Timer, TrendCharts, Location, Clock, Edit, Delete, VideoPlay, VideoPause, ZoomIn, Search } from '@element-plus/icons-vue'

const activeTab = ref('all')
const searchKeyword = ref('')
const showAddDialog = ref(false)
const editingSpace = ref(null)
const formRef = ref()
const fileInput = ref()
const submitting = ref(false)
const showMapPicker = ref(false)
const mapSearchKeyword = ref('')
const selectedLocation = ref(null)
const showImagePreview = ref(false)
const previewImageUrl = ref('')
let mapInstance = null
let mapMarker = null

const stats = reactive({ total: 8, available: 6, renting: 2, monthIncome: 3580 })

const tabs = [
  { label: '全部', value: 'all' },
  { label: '可预约', value: 'available' },
  { label: '出租中', value: 'renting' },
  { label: '已下架', value: 'offline' }
]

const spaces = ref([
  { id: 1001, title: '红谷滩万达广场停车场', address: '南昌市红谷滩区红谷中大道1568号', price: 8, availableTime: '全天24小时', status: 1, orderCount: 156, rating: 4.9, totalIncome: 4680, image: 'https://images.unsplash.com/photo-1590674899484-d5640e854abe?w=400' },
  { id: 1002, title: '八一广场地下停车场', address: '南昌市东湖区八一大道376号', price: 10, availableTime: '06:00-23:00', status: 1, orderCount: 203, rating: 4.8, totalIncome: 6090, image: 'https://images.unsplash.com/photo-1573348722427-f1d6819fdf98?w=400' },
  { id: 1003, title: '绿地中央广场停车位', address: '南昌市红谷滩区绿地中央广场B1层', price: 6, availableTime: '07:00-22:00', status: 2, orderCount: 89, rating: 4.7, totalIncome: 2670, image: 'https://images.unsplash.com/photo-1506521781263-d8422e82f27a?w=400' },
  { id: 1004, title: '南昌西站停车场', address: '南昌市红谷滩区西站大街999号', price: 12, availableTime: '全天24小时', status: 1, orderCount: 312, rating: 4.6, totalIncome: 9360, image: 'https://images.unsplash.com/photo-1470224114660-3f6686c562eb?w=400' },
  { id: 1005, title: '秋水广场地下车库', address: '南昌市红谷滩区赣江中大道', price: 5, availableTime: '08:00-22:00', status: 1, orderCount: 178, rating: 4.8, totalIncome: 4450, image: 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400' },
  { id: 1006, title: '滕王阁景区停车场', address: '南昌市东湖区仿古街58号', price: 15, availableTime: '07:00-21:00', status: 1, orderCount: 267, rating: 4.5, totalIncome: 8010, image: 'https://images.unsplash.com/photo-1545179605-1296651e9d43?w=400' },
  { id: 1007, title: '南昌大学前湖校区停车场', address: '南昌市红谷滩区学府大道999号', price: 4, availableTime: '06:00-22:00', status: 2, orderCount: 145, rating: 4.9, totalIncome: 2900, image: 'https://images.unsplash.com/photo-1621929747188-0b4dc28498d2?w=400' },
  { id: 1008, title: '铜锣湾广场停车位', address: '南昌市西湖区中山路380号', price: 8, availableTime: '09:00-22:00', status: 1, orderCount: 198, rating: 4.7, totalIncome: 5940, image: 'https://images.unsplash.com/photo-1573348722427-f1d6819fdf98?w=400' }
])

const spaceForm = reactive({
  title: '',
  region: [],
  address: '',
  type: 'standard',
  price: 10,
  startTime: '08:00',
  endTime: '22:00',
  availableDays: [1, 2, 3, 4, 5, 6, 7],
  description: '',
  facilities: [],
  images: [],
  location: '',
  contactName: '',
  contactPhone: ''
})

const formRules = {
  title: [{ required: true, message: '请输入车位名称', trigger: 'blur' }],
  region: [{ required: true, message: '请选择所在地区', trigger: 'change' }],
  address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }],
  type: [{ required: true, message: '请选择车位类型', trigger: 'change' }],
  price: [{ required: true, message: '请设置收费标准', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

const regionOptions = [
  { value: 'beijing', label: '北京市', children: [
    { value: 'chaoyang', label: '朝阳区' },
    { value: 'haidian', label: '海淀区' },
    { value: 'xicheng', label: '西城区' },
    { value: 'dongcheng', label: '东城区' }
  ]}
]

const filteredSpaces = computed(() => {
  let result = spaces.value
  if (activeTab.value !== 'all') {
    const statusMap = { available: 1, renting: 2, offline: 0 }
    result = result.filter(s => s.status === statusMap[activeTab.value])
  }
  if (searchKeyword.value) {
    result = result.filter(s => s.title.includes(searchKeyword.value) || s.address.includes(searchKeyword.value))
  }
  return result
})

const getStatusClass = (status) => {
  const classes = { 0: 'offline', 1: 'available', 2: 'renting' }
  return classes[status]
}

const getStatusText = (status) => {
  const texts = { 0: '已下架', 1: '可预约', 2: '出租中' }
  return texts[status]
}

const handleEdit = (space) => {
  editingSpace.value = space
  Object.assign(spaceForm, space)
  showAddDialog.value = true
}

const handleToggle = (space) => {
  space.status = space.status === 1 ? 0 : 1
  ElMessage.success(space.status === 1 ? '车位已上架' : '车位已下架')
}

const handleDelete = (space) => {
  ElMessageBox.confirm('确定要删除该车位吗？', '提示', { type: 'warning' }).then(() => {
    const index = spaces.value.findIndex(s => s.id === space.id)
    spaces.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  formRef.value.validate((valid) => {
    if (!valid) return
    
    submitting.value = true
    
    // 模拟提交
    setTimeout(() => {
      if (editingSpace.value) {
        // 编辑模式
        const index = spaces.value.findIndex(s => s.id === editingSpace.value.id)
        if (index !== -1) {
          spaces.value[index] = {
            ...spaces.value[index],
            title: spaceForm.title,
            address: spaceForm.address,
            price: spaceForm.price,
            availableTime: spaceForm.startTime === '00:00' && spaceForm.endTime === '23:30' ? '全天24小时' : `${spaceForm.startTime}-${spaceForm.endTime}`,
            image: spaceForm.images[0] || spaces.value[index].image
          }
        }
        ElMessage.success('修改成功')
      } else {
        // 新增模式
        const newSpace = {
          id: Date.now(),
          title: spaceForm.title,
          address: spaceForm.address,
          price: spaceForm.price,
          availableTime: spaceForm.startTime === '00:00' && spaceForm.endTime === '23:30' ? '全天24小时' : `${spaceForm.startTime}-${spaceForm.endTime}`,
          status: 0, // 待审核
          orderCount: 0,
          rating: 0,
          totalIncome: 0,
          image: spaceForm.images[0] || 'https://images.unsplash.com/photo-1590674899484-d5640e854abe?w=400'
        }
        spaces.value.unshift(newSpace)
        stats.total++
        ElMessage.success('发布成功，等待管理员审核')
      }
      
      submitting.value = false
      showAddDialog.value = false
      resetForm()
    }, 1000)
  })
}

const resetForm = () => {
  editingSpace.value = null
  Object.assign(spaceForm, {
    title: '',
    region: [],
    address: '',
    type: 'standard',
    price: 10,
    startTime: '08:00',
    endTime: '22:00',
    availableDays: [1, 2, 3, 4, 5, 6, 7],
    description: '',
    facilities: [],
    images: [],
    location: '',
    contactName: '',
    contactPhone: ''
  })
}

// 图片上传相关
const triggerUpload = () => {
  fileInput.value.click()
}

const handleFileChange = (e) => {
  const files = Array.from(e.target.files)
  const maxSize = 5 * 1024 * 1024 // 5MB
  
  files.forEach(file => {
    if (spaceForm.images.length >= 6) {
      ElMessage.warning('最多上传6张图片')
      return
    }
    
    if (file.size > maxSize) {
      ElMessage.warning(`${file.name} 超过5MB限制`)
      return
    }
    
    // 模拟上传，实际项目中应该上传到服务器
    const reader = new FileReader()
    reader.onload = (event) => {
      spaceForm.images.push(event.target.result)
    }
    reader.readAsDataURL(file)
  })
  
  // 清空input以便重复选择同一文件
  e.target.value = ''
}

const removeImage = (index) => {
  spaceForm.images.splice(index, 1)
}

const previewImage = (url) => {
  previewImageUrl.value = url
  showImagePreview.value = true
}

// 地图选点相关
const initMapPicker = () => {
  if (!window.AMap || mapInstance) return
  
  mapInstance = new AMap.Map('map-picker', {
    zoom: 14,
    center: [116.397428, 39.90923],
    mapStyle: 'amap://styles/dark'
  })
  
  // 点击地图选点
  mapInstance.on('click', (e) => {
    const lnglat = e.lnglat
    setMapMarker(lnglat)
    
    // 逆地理编码获取地址
    const geocoder = new AMap.Geocoder()
    geocoder.getAddress([lnglat.lng, lnglat.lat], (status, result) => {
      if (status === 'complete') {
        selectedLocation.value = {
          lng: lnglat.lng,
          lat: lnglat.lat,
          address: result.regeocode.formattedAddress
        }
      }
    })
  })
}

const setMapMarker = (lnglat) => {
  if (mapMarker) {
    mapInstance.remove(mapMarker)
  }
  mapMarker = new AMap.Marker({
    position: [lnglat.lng, lnglat.lat],
    icon: new AMap.Icon({
      size: new AMap.Size(32, 32),
      image: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_r.png'
    })
  })
  mapInstance.add(mapMarker)
}

const searchMapAddress = () => {
  if (!mapSearchKeyword.value.trim() || !mapInstance) return
  
  const geocoder = new AMap.Geocoder()
  geocoder.getLocation(mapSearchKeyword.value, (status, result) => {
    if (status === 'complete' && result.geocodes.length) {
      const location = result.geocodes[0].location
      mapInstance.setCenter([location.lng, location.lat])
      mapInstance.setZoom(16)
      setMapMarker(location)
      selectedLocation.value = {
        lng: location.lng,
        lat: location.lat,
        address: result.geocodes[0].formattedAddress
      }
    } else {
      ElMessage.warning('未找到该地址')
    }
  })
}

const confirmLocation = () => {
  if (selectedLocation.value) {
    spaceForm.address = selectedLocation.value.address
    spaceForm.location = `${selectedLocation.value.lng},${selectedLocation.value.lat}`
    showMapPicker.value = false
  }
}

// 监听地图弹窗打开
import { watch } from 'vue'
watch(showMapPicker, (val) => {
  if (val) {
    nextTick(() => {
      initMapPicker()
    })
  }
})
</script>

<style lang="scss" scoped>
.my-spaces-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32px;
  
  .header-left {
    h1 {
      font-size: 28px;
      color: #fff;
      margin-bottom: 8px;
    }
    
    p {
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.stats-grid {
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
  
  .stat-content {
    .stat-value {
      display: block;
      font-size: 24px;
      font-weight: 700;
      color: #fff;
    }
    
    .stat-label {
      font-size: 13px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.filter-tabs {
  display: flex;
  gap: 8px;
  
  .tab-btn {
    padding: 10px 20px;
    background: rgba(19, 26, 53, 0.8);
    border: 1px solid rgba(0, 212, 255, 0.15);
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

.space-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
}

.space-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  overflow: hidden;
  transition: all 0.3s;
  
  &:hover {
    border-color: rgba(0, 212, 255, 0.3);
    transform: translateY(-4px);
    
    .space-actions {
      opacity: 1;
    }
  }
}

.space-image {
  position: relative;
  height: 180px;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  
  .space-status {
    position: absolute;
    top: 16px;
    left: 16px;
    padding: 6px 14px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 600;
    
    &.available {
      background: rgba(16, 185, 129, 0.9);
      color: #fff;
    }
    
    &.renting {
      background: rgba(245, 158, 11, 0.9);
      color: #fff;
    }
    
    &.offline {
      background: rgba(107, 114, 128, 0.9);
      color: #fff;
    }
  }
  
  .space-actions {
    position: absolute;
    top: 16px;
    right: 16px;
    display: flex;
    gap: 8px;
    opacity: 0;
    transition: opacity 0.3s;
  }
}

.space-content {
  padding: 20px;
  
  h3 {
    font-size: 16px;
    color: #fff;
    margin-bottom: 10px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
  
  .address {
    display: flex;
    align-items: center;
    gap: 6px;
    color: rgba(255, 255, 255, 0.5);
    font-size: 13px;
    margin-bottom: 16px;
    
    .el-icon {
      color: #00d4ff;
    }
  }
  
  .space-meta {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    padding-bottom: 16px;
    border-bottom: 1px solid rgba(0, 212, 255, 0.1);
    
    .price {
      font-size: 24px;
      font-weight: 700;
      color: #00d4ff;
      
      small {
        font-size: 12px;
        font-weight: 400;
        color: rgba(255, 255, 255, 0.5);
      }
    }
    
    .time {
      display: flex;
      align-items: center;
      gap: 6px;
      color: rgba(255, 255, 255, 0.6);
      font-size: 13px;
      
      .el-icon {
        color: #00d4ff;
      }
    }
  }
  
  .space-stats {
    display: flex;
    justify-content: space-around;
    
    .stat {
      text-align: center;
      
      .value {
        display: block;
        font-size: 18px;
        font-weight: 600;
        color: #fff;
      }
      
      .label {
        font-size: 12px;
        color: rgba(255, 255, 255, 0.4);
      }
    }
  }
}

.form-row {
  display: flex;
  gap: 16px;
}

.upload-container {
  .upload-list {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    margin-bottom: 8px;
  }
  
  .upload-item {
    position: relative;
    width: 120px;
    height: 120px;
    border-radius: 12px;
    overflow: hidden;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .upload-item-actions {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: rgba(0, 0, 0, 0.6);
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 16px;
      opacity: 0;
      transition: opacity 0.3s;
      
      .el-icon {
        font-size: 20px;
        color: #fff;
        cursor: pointer;
        
        &:hover {
          color: #00d4ff;
        }
      }
    }
    
    &:hover .upload-item-actions {
      opacity: 1;
    }
    
    .cover-tag {
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
      color: #fff;
      font-size: 11px;
      text-align: center;
      padding: 4px;
    }
  }
  
  .upload-hint {
    font-size: 12px;
    color: rgba(255, 255, 255, 0.4);
    margin-top: 8px;
  }
}

.upload-area {
  width: 120px;
  height: 120px;
  border: 2px dashed rgba(0, 212, 255, 0.3);
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  cursor: pointer;
  transition: all 0.3s;
  
  .el-icon {
    font-size: 28px;
    color: rgba(0, 212, 255, 0.5);
  }
  
  span {
    font-size: 12px;
    color: rgba(255, 255, 255, 0.5);
  }
  
  .upload-tip {
    font-size: 11px;
    color: rgba(255, 255, 255, 0.3);
  }
  
  &:hover {
    border-color: #00d4ff;
    background: rgba(0, 212, 255, 0.05);
  }
}

.map-picker-container {
  .map-search {
    margin-bottom: 12px;
  }
  
  .map-picker {
    width: 100%;
    height: 350px;
    border-radius: 12px;
    overflow: hidden;
  }
  
  .selected-location {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-top: 12px;
    padding: 12px 16px;
    background: rgba(0, 212, 255, 0.1);
    border-radius: 8px;
    color: #fff;
    font-size: 14px;
    
    .el-icon {
      color: #00d4ff;
    }
  }
}

:deep(.el-input__wrapper), :deep(.el-select__wrapper), :deep(.el-textarea__inner) {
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
