<template>
  <div class="publish-space-page">
    <div class="page-header">
      <div class="header-content">
        <h1>发布车位</h1>
        <p>填写车位信息，审核通过后即可开始出租</p>
      </div>
      <div class="steps-indicator">
        <div class="step" :class="{ active: currentStep >= 1, done: currentStep > 1 }">
          <span class="step-num">1</span>
          <span class="step-text">基本信息</span>
        </div>
        <div class="step-line" :class="{ active: currentStep > 1 }"></div>
        <div class="step" :class="{ active: currentStep >= 2, done: currentStep > 2 }">
          <span class="step-num">2</span>
          <span class="step-text">位置图片</span>
        </div>
        <div class="step-line" :class="{ active: currentStep > 2 }"></div>
        <div class="step" :class="{ active: currentStep >= 3 }">
          <span class="step-num">3</span>
          <span class="step-text">确认发布</span>
        </div>
      </div>
    </div>

    <div class="form-container">
      <!-- Step 1: 基本信息 -->
      <div class="form-step" v-show="currentStep === 1">
        <div class="form-section">
          <h3><el-icon><Document /></el-icon> 车位基本信息</h3>
          <el-form :model="form" :rules="rules" ref="formRef1" label-position="top">
            <el-form-item label="车位名称" prop="title">
              <el-input v-model="form.title" placeholder="如：阳光花园A区地下停车位" maxlength="50" show-word-limit />
            </el-form-item>
            
            <div class="form-row">
              <el-form-item label="车位类型" prop="type" style="flex: 1">
                <el-select v-model="form.type" placeholder="选择类型" style="width: 100%">
                  <el-option label="标准车位" value="standard" />
                  <el-option label="大型车位(SUV)" value="large" />
                  <el-option label="新能源车位(带充电)" value="ev" />
                  <el-option label="机械车位" value="mechanical" />
                </el-select>
              </el-form-item>
              <el-form-item label="收费标准" prop="price" style="flex: 1">
                <el-input v-model.number="form.price" placeholder="每小时收费">
                  <template #append>元/小时</template>
                </el-input>
              </el-form-item>
            </div>
            
            <div class="form-row">
              <el-form-item label="可用开始时间" prop="startTime" style="flex: 1">
                <el-time-select v-model="form.startTime" start="00:00" step="00:30" end="23:30" placeholder="开始时间" style="width: 100%" />
              </el-form-item>
              <el-form-item label="可用结束时间" prop="endTime" style="flex: 1">
                <el-time-select v-model="form.endTime" start="00:00" step="00:30" end="23:30" placeholder="结束时间" style="width: 100%" />
              </el-form-item>
            </div>
            
            <el-form-item label="可用日期">
              <el-checkbox-group v-model="form.availableDays" class="days-group">
                <el-checkbox :label="1">周一</el-checkbox>
                <el-checkbox :label="2">周二</el-checkbox>
                <el-checkbox :label="3">周三</el-checkbox>
                <el-checkbox :label="4">周四</el-checkbox>
                <el-checkbox :label="5">周五</el-checkbox>
                <el-checkbox :label="6">周六</el-checkbox>
                <el-checkbox :label="7">周日</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            
            <el-form-item label="配套设施">
              <el-checkbox-group v-model="form.facilities" class="facility-group">
                <el-checkbox label="监控"><el-icon><VideoCamera /></el-icon> 监控</el-checkbox>
                <el-checkbox label="照明"><el-icon><Sunny /></el-icon> 照明</el-checkbox>
                <el-checkbox label="充电桩"><el-icon><Lightning /></el-icon> 充电桩</el-checkbox>
                <el-checkbox label="洗车"><el-icon><Brush /></el-icon> 洗车</el-checkbox>
                <el-checkbox label="安保"><el-icon><User /></el-icon> 安保</el-checkbox>
                <el-checkbox label="遮阳棚"><el-icon><Umbrella /></el-icon> 遮阳棚</el-checkbox>
                <el-checkbox label="地锁"><el-icon><Lock /></el-icon> 地锁</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            
            <el-form-item label="车位描述" prop="description">
              <el-input v-model="form.description" type="textarea" :rows="4" placeholder="描述您的车位特点，如：位置好找、有监控、靠近电梯等..." maxlength="500" show-word-limit />
            </el-form-item>
          </el-form>
        </div>
      </div>

      <!-- Step 2: 位置图片 -->
      <div class="form-step" v-show="currentStep === 2">
        <div class="form-section">
          <h3><el-icon><Location /></el-icon> 车位位置</h3>
          <el-form :model="form" :rules="rules" ref="formRef2" label-position="top">
            <div class="form-row">
              <el-form-item label="所在城市" prop="city" style="flex: 1">
                <el-cascader v-model="form.region" :options="regionOptions" placeholder="选择城市" style="width: 100%" />
              </el-form-item>
              <el-form-item label="详细地址" prop="address" style="flex: 2">
                <el-input v-model="form.address" placeholder="请输入详细地址" />
              </el-form-item>
            </div>
            
            <el-form-item label="地图定位">
              <div class="map-container">
                <div class="map-search">
                  <el-input v-model="mapKeyword" placeholder="搜索地址定位" @keyup.enter="searchAddress">
                    <template #append>
                      <el-button @click="searchAddress"><el-icon><Search /></el-icon></el-button>
                    </template>
                  </el-input>
                </div>
                <div id="publish-map" class="map-box"></div>
                <div class="location-info" v-if="form.location">
                  <el-icon><Location /></el-icon>
                  <span>已选择: {{ form.address }}</span>
                </div>
              </div>
            </el-form-item>
          </el-form>
        </div>
        
        <div class="form-section">
          <h3><el-icon><Picture /></el-icon> 车位图片</h3>
          <div class="upload-container">
            <div class="upload-list">
              <div class="upload-item" v-for="(img, index) in form.images" :key="index">
                <img :src="img" alt="车位图片" />
                <div class="upload-item-actions">
                  <el-icon @click="previewImage(img)"><ZoomIn /></el-icon>
                  <el-icon @click="removeImage(index)"><Delete /></el-icon>
                </div>
                <span class="cover-tag" v-if="index === 0">封面</span>
              </div>
              <div class="upload-area" @click="triggerUpload" v-if="form.images.length < 6">
                <el-icon><Plus /></el-icon>
                <span>上传图片</span>
                <span class="upload-tip">{{ form.images.length }}/6</span>
              </div>
            </div>
            <input type="file" ref="fileInput" accept="image/*" multiple @change="handleFileChange" style="display: none" />
            <p class="upload-hint">支持 JPG、PNG 格式，单张不超过 5MB，最多上传 6 张，第一张为封面</p>
          </div>
        </div>
      </div>

      <!-- Step 3: 确认发布 -->
      <div class="form-step" v-show="currentStep === 3">
        <div class="preview-container">
          <div class="preview-card">
            <div class="preview-image">
              <img :src="form.images[0] || 'https://images.unsplash.com/photo-1590674899484-d5640e854abe?w=400'" alt="车位图片" />
              <div class="preview-badge">待审核</div>
            </div>
            <div class="preview-content">
              <h2>{{ form.title || '车位名称' }}</h2>
              <p class="preview-address"><el-icon><Location /></el-icon> {{ form.address || '详细地址' }}</p>
              <div class="preview-meta">
                <span class="price">¥{{ form.price || 0 }}<small>/小时</small></span>
                <span class="time"><el-icon><Clock /></el-icon> {{ form.startTime || '08:00' }} - {{ form.endTime || '22:00' }}</span>
              </div>
              <div class="preview-facilities" v-if="form.facilities.length">
                <span class="facility-tag" v-for="f in form.facilities" :key="f">{{ f }}</span>
              </div>
              <p class="preview-desc">{{ form.description || '暂无描述' }}</p>
            </div>
          </div>
          
          <div class="submit-notice">
            <el-icon><InfoFilled /></el-icon>
            <div class="notice-content">
              <h4>发布须知</h4>
              <ul>
                <li>车位信息提交后将进入审核流程，预计1-2个工作日完成审核</li>
                <li>审核通过后，您的车位将在平台上展示，用户可以进行预约</li>
                <li>请确保车位信息真实有效，虚假信息将被下架处理</li>
                <li>您可以随时在"我的车位"中修改车位信息或下架车位</li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部操作栏 -->
    <div class="form-footer">
      <el-button v-if="currentStep > 1" @click="prevStep">上一步</el-button>
      <el-button v-if="currentStep < 3" type="primary" @click="nextStep">下一步</el-button>
      <el-button v-if="currentStep === 3" type="primary" @click="handleSubmit" :loading="submitting">
        <el-icon><Upload /></el-icon> 提交审核
      </el-button>
    </div>

    <!-- Image Preview -->
    <el-image-viewer v-if="showPreview" :url-list="[previewUrl]" @close="showPreview = false" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Document, Location, Picture, Plus, Delete, ZoomIn, Search, Clock, InfoFilled, Upload, VideoCamera, Sunny, Lightning, Brush, User, Umbrella, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const currentStep = ref(1)
const formRef1 = ref()
const formRef2 = ref()
const fileInput = ref()
const submitting = ref(false)
const mapKeyword = ref('')
const showPreview = ref(false)
const previewUrl = ref('')
let map = null
let marker = null

const form = reactive({
  title: '',
  type: 'standard',
  price: 8,
  startTime: '08:00',
  endTime: '22:00',
  availableDays: [1, 2, 3, 4, 5, 6, 7],
  facilities: [],
  description: '',
  region: [],
  address: '',
  location: '',
  images: []
})

const rules = {
  title: [{ required: true, message: '请输入车位名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择车位类型', trigger: 'change' }],
  price: [{ required: true, message: '请设置收费标准', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const regionOptions = [
  { value: 'beijing', label: '北京市', children: [
    { value: 'chaoyang', label: '朝阳区' },
    { value: 'haidian', label: '海淀区' },
    { value: 'xicheng', label: '西城区' },
    { value: 'dongcheng', label: '东城区' },
    { value: 'fengtai', label: '丰台区' }
  ]},
  { value: 'shanghai', label: '上海市', children: [
    { value: 'pudong', label: '浦东新区' },
    { value: 'huangpu', label: '黄浦区' },
    { value: 'xuhui', label: '徐汇区' }
  ]},
  { value: 'hangzhou', label: '杭州市', children: [
    { value: 'xihu', label: '西湖区' },
    { value: 'binjiang', label: '滨江区' },
    { value: 'xiaoshan', label: '萧山区' }
  ]}
]

const nextStep = async () => {
  if (currentStep.value === 1) {
    try {
      await formRef1.value.validate()
      currentStep.value = 2
      nextTick(() => initMap())
    } catch {}
  } else if (currentStep.value === 2) {
    if (!form.address) {
      ElMessage.warning('请填写详细地址')
      return
    }
    currentStep.value = 3
  }
}

const prevStep = () => {
  currentStep.value--
}

const initMap = () => {
  if (!window.AMap || map) return
  
  map = new AMap.Map('publish-map', {
    zoom: 14,
    center: [116.397428, 39.90923],
    mapStyle: 'amap://styles/dark'
  })
  
  map.on('click', (e) => {
    setMarker(e.lnglat)
    const geocoder = new AMap.Geocoder()
    geocoder.getAddress([e.lnglat.lng, e.lnglat.lat], (status, result) => {
      if (status === 'complete') {
        form.address = result.regeocode.formattedAddress
        form.location = `${e.lnglat.lng},${e.lnglat.lat}`
      }
    })
  })
}

const setMarker = (lnglat) => {
  if (marker) map.remove(marker)
  marker = new AMap.Marker({ position: [lnglat.lng, lnglat.lat] })
  map.add(marker)
}

const searchAddress = () => {
  if (!mapKeyword.value.trim() || !map) return
  const geocoder = new AMap.Geocoder()
  geocoder.getLocation(mapKeyword.value, (status, result) => {
    if (status === 'complete' && result.geocodes.length) {
      const loc = result.geocodes[0].location
      map.setCenter([loc.lng, loc.lat])
      map.setZoom(16)
      setMarker(loc)
      form.address = result.geocodes[0].formattedAddress
      form.location = `${loc.lng},${loc.lat}`
    } else {
      ElMessage.warning('未找到该地址')
    }
  })
}

const triggerUpload = () => fileInput.value.click()

const handleFileChange = (e) => {
  const files = Array.from(e.target.files)
  files.forEach(file => {
    if (form.images.length >= 6) return
    if (file.size > 5 * 1024 * 1024) {
      ElMessage.warning(`${file.name} 超过5MB限制`)
      return
    }
    const reader = new FileReader()
    reader.onload = (ev) => form.images.push(ev.target.result)
    reader.readAsDataURL(file)
  })
  e.target.value = ''
}

const removeImage = (index) => form.images.splice(index, 1)

const previewImage = (url) => {
  previewUrl.value = url
  showPreview.value = true
}

const handleSubmit = () => {
  submitting.value = true
  setTimeout(() => {
    submitting.value = false
    ElMessage.success('发布成功，等待管理员审核')
    router.push('/my-spaces')
  }, 1500)
}
</script>

<style lang="scss" scoped>
.publish-space-page {
  max-width: 900px;
  margin: 0 auto;
  padding-bottom: 100px;
}

.page-header {
  margin-bottom: 32px;
  
  .header-content {
    margin-bottom: 24px;
    h1 { font-size: 28px; color: #fff; margin-bottom: 8px; }
    p { color: rgba(255, 255, 255, 0.5); }
  }
  
  .steps-indicator {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 0;
    
    .step {
      display: flex;
      align-items: center;
      gap: 8px;
      
      .step-num {
        width: 32px; height: 32px;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.1);
        border: 2px solid rgba(255, 255, 255, 0.2);
        display: flex;
        align-items: center;
        justify-content: center;
        color: rgba(255, 255, 255, 0.5);
        font-weight: 600;
        transition: all 0.3s;
      }
      
      .step-text {
        color: rgba(255, 255, 255, 0.5);
        font-size: 14px;
      }
      
      &.active {
        .step-num {
          background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
          border-color: transparent;
          color: #fff;
        }
        .step-text { color: #fff; }
      }
      
      &.done .step-num {
        background: #10b981;
        border-color: transparent;
        color: #fff;
      }
    }
    
    .step-line {
      width: 60px; height: 2px;
      background: rgba(255, 255, 255, 0.1);
      margin: 0 16px;
      transition: all 0.3s;
      
      &.active { background: linear-gradient(90deg, #00d4ff 0%, #7c3aed 100%); }
    }
  }
}

.form-container {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 32px;
}

.form-section {
  margin-bottom: 32px;
  
  h3 {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 18px;
    color: #fff;
    margin-bottom: 24px;
    padding-bottom: 12px;
    border-bottom: 1px solid rgba(0, 212, 255, 0.1);
    
    .el-icon { color: #00d4ff; }
  }
}

.form-row {
  display: flex;
  gap: 20px;
}

.days-group, .facility-group {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  
  :deep(.el-checkbox) {
    margin-right: 0;
    padding: 8px 16px;
    background: rgba(0, 212, 255, 0.05);
    border: 1px solid rgba(0, 212, 255, 0.15);
    border-radius: 8px;
    
    &.is-checked {
      background: rgba(0, 212, 255, 0.15);
      border-color: #00d4ff;
    }
  }
}

.map-container {
  .map-search { margin-bottom: 12px; }
  .map-box { width: 100%; height: 300px; border-radius: 12px; overflow: hidden; }
  .location-info {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-top: 12px;
    padding: 12px;
    background: rgba(0, 212, 255, 0.1);
    border-radius: 8px;
    color: #fff;
    .el-icon { color: #00d4ff; }
  }
}

.upload-container {
  .upload-list { display: flex; flex-wrap: wrap; gap: 12px; margin-bottom: 8px; }
  
  .upload-item {
    position: relative;
    width: 140px; height: 140px;
    border-radius: 12px;
    overflow: hidden;
    
    img { width: 100%; height: 100%; object-fit: cover; }
    
    .upload-item-actions {
      position: absolute;
      inset: 0;
      background: rgba(0, 0, 0, 0.6);
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 16px;
      opacity: 0;
      transition: opacity 0.3s;
      
      .el-icon { font-size: 22px; color: #fff; cursor: pointer; &:hover { color: #00d4ff; } }
    }
    
    &:hover .upload-item-actions { opacity: 1; }
    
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
  
  .upload-area {
    width: 140px; height: 140px;
    border: 2px dashed rgba(0, 212, 255, 0.3);
    border-radius: 12px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 4px;
    cursor: pointer;
    transition: all 0.3s;
    
    .el-icon { font-size: 32px; color: rgba(0, 212, 255, 0.5); }
    span { font-size: 13px; color: rgba(255, 255, 255, 0.5); }
    .upload-tip { font-size: 11px; color: rgba(255, 255, 255, 0.3); }
    
    &:hover { border-color: #00d4ff; background: rgba(0, 212, 255, 0.05); }
  }
  
  .upload-hint { font-size: 12px; color: rgba(255, 255, 255, 0.4); }
}

.preview-container {
  .preview-card {
    display: flex;
    gap: 24px;
    background: rgba(0, 212, 255, 0.05);
    border: 1px solid rgba(0, 212, 255, 0.15);
    border-radius: 16px;
    overflow: hidden;
    margin-bottom: 24px;
    
    .preview-image {
      position: relative;
      width: 280px;
      min-height: 240px;
      
      img { width: 100%; height: 100%; object-fit: cover; }
      
      .preview-badge {
        position: absolute;
        top: 12px;
        left: 12px;
        padding: 6px 14px;
        background: rgba(245, 158, 11, 0.9);
        border-radius: 20px;
        color: #fff;
        font-size: 12px;
        font-weight: 600;
      }
    }
    
    .preview-content {
      flex: 1;
      padding: 24px 24px 24px 0;
      
      h2 { font-size: 22px; color: #fff; margin-bottom: 12px; }
      
      .preview-address {
        display: flex;
        align-items: center;
        gap: 6px;
        color: rgba(255, 255, 255, 0.6);
        font-size: 14px;
        margin-bottom: 16px;
        .el-icon { color: #00d4ff; }
      }
      
      .preview-meta {
        display: flex;
        align-items: center;
        gap: 24px;
        margin-bottom: 16px;
        
        .price {
          font-size: 28px;
          font-weight: 700;
          color: #00d4ff;
          small { font-size: 14px; font-weight: 400; color: rgba(255, 255, 255, 0.5); }
        }
        
        .time {
          display: flex;
          align-items: center;
          gap: 6px;
          color: rgba(255, 255, 255, 0.6);
          .el-icon { color: #00d4ff; }
        }
      }
      
      .preview-facilities {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
        margin-bottom: 16px;
        
        .facility-tag {
          padding: 4px 12px;
          background: rgba(0, 212, 255, 0.1);
          border-radius: 20px;
          color: #00d4ff;
          font-size: 12px;
        }
      }
      
      .preview-desc {
        color: rgba(255, 255, 255, 0.5);
        font-size: 14px;
        line-height: 1.6;
      }
    }
  }
  
  .submit-notice {
    display: flex;
    gap: 16px;
    padding: 20px;
    background: rgba(245, 158, 11, 0.1);
    border: 1px solid rgba(245, 158, 11, 0.3);
    border-radius: 12px;
    
    > .el-icon { font-size: 24px; color: #f59e0b; flex-shrink: 0; }
    
    .notice-content {
      h4 { color: #f59e0b; margin-bottom: 8px; }
      ul {
        margin: 0;
        padding-left: 20px;
        li { color: rgba(255, 255, 255, 0.7); font-size: 14px; line-height: 1.8; }
      }
    }
  }
}

.form-footer {
  position: fixed;
  bottom: 0;
  left: 260px;
  right: 0;
  padding: 20px 40px;
  background: rgba(19, 26, 53, 0.95);
  border-top: 1px solid rgba(0, 212, 255, 0.1);
  display: flex;
  justify-content: center;
  gap: 16px;
  z-index: 100;
}

:deep(.el-input__wrapper), :deep(.el-select__wrapper), :deep(.el-textarea__inner) {
  background: rgba(0, 212, 255, 0.05);
  border: 1px solid rgba(0, 212, 255, 0.2);
  box-shadow: none;
}

:deep(.el-form-item__label) {
  color: rgba(255, 255, 255, 0.8);
}
</style>
