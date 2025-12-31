<template>
  <div class="space-manage-page">
    <div class="page-header">
      <h1>车位管理</h1>
      <div class="header-actions">
        <el-button plain @click="handleExport"><el-icon><Download /></el-icon> 导出</el-button>
        <el-button type="primary" @click="showAddDialog = true"><el-icon><Plus /></el-icon> 添加车位</el-button>
      </div>
    </div>

    <!-- Stats -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #00d4ff 0%, #0099cc 100%)">
          <el-icon><Grid /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.total }}</span>
          <span class="stat-label">总车位数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #10b981 0%, #059669 100%)">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.available }}</span>
          <span class="stat-label">可预约</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%)">
          <el-icon><Timer /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.renting }}</span>
          <span class="stat-label">出租中</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%)">
          <el-icon><Warning /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.pending }}</span>
          <span class="stat-label">待审核</span>
        </div>
      </div>
    </div>

    <!-- Filter -->
    <div class="filter-bar">
      <div class="filter-left">
        <el-input v-model="searchKeyword" placeholder="搜索车位名称/地址" prefix-icon="Search" style="width: 260px" />
        <el-select v-model="statusFilter" placeholder="状态" style="width: 120px">
          <el-option label="全部" value="" />
          <el-option label="可预约" :value="1" />
          <el-option label="出租中" :value="2" />
          <el-option label="已下架" :value="0" />
          <el-option label="待审核" :value="3" />
        </el-select>
        <el-select v-model="regionFilter" placeholder="地区" style="width: 140px">
          <el-option label="全部" value="" />
          <el-option label="朝阳区" value="chaoyang" />
          <el-option label="海淀区" value="haidian" />
          <el-option label="西城区" value="xicheng" />
          <el-option label="东城区" value="dongcheng" />
        </el-select>
      </div>
      <div class="filter-right">
        <el-radio-group v-model="viewMode">
          <el-radio-button label="table"><el-icon><List /></el-icon></el-radio-button>
          <el-radio-button label="grid"><el-icon><Grid /></el-icon></el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- Table View -->
    <div class="table-card" v-if="viewMode === 'table'">
      <el-table :data="filteredSpaces" style="width: 100%">
        <el-table-column type="selection" width="50" />
        <el-table-column label="车位信息" min-width="280">
          <template #default="{ row }">
            <div class="space-cell">
              <img :src="row.image || 'https://picsum.photos/80/60?random=' + row.id" alt="space" class="space-image" />
              <div class="space-info">
                <span class="space-name">{{ row.title }}</span>
                <span class="space-address"><el-icon><Location /></el-icon> {{ row.address }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="车位主" width="140">
          <template #default="{ row }">
            <div class="owner-cell">
              <img :src="row.ownerAvatar" alt="owner" />
              <span>{{ row.ownerName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="100">
          <template #default="{ row }">
            <span class="price">¥{{ row.price }}/时</span>
          </template>
        </el-table-column>
        <el-table-column label="订单数" width="80">
          <template #default="{ row }">
            <span>{{ row.orderCount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="80">
          <template #default="{ row }">
            <span class="rating"><el-icon><Star /></el-icon> {{ row.rating }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" effect="dark" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 3" type="success" link size="small" @click="handleApprove(row)">通过</el-button>
            <el-button v-if="row.status === 3" type="warning" link size="small" @click="handleReject(row)">拒绝</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <span class="total-info">共 {{ filteredSpaces.length }} 个车位</span>
        <el-pagination background layout="prev, pager, next" :total="spaces.length" :page-size="10" />
      </div>
    </div>

    <!-- Grid View -->
    <div class="grid-view" v-else>
      <div class="space-grid">
        <div class="space-card" v-for="space in filteredSpaces" :key="space.id">
          <div class="card-image">
            <img :src="space.image || 'https://picsum.photos/400/200?random=' + space.id" alt="space" />
            <div class="card-status" :class="getStatusClass(space.status)">{{ getStatusText(space.status) }}</div>
            <div class="card-actions">
              <el-button circle size="small" @click="handleEdit(space)"><el-icon><Edit /></el-icon></el-button>
              <el-button circle size="small" type="danger" @click="handleDelete(space)"><el-icon><Delete /></el-icon></el-button>
            </div>
          </div>
          <div class="card-content">
            <h3>{{ space.title }}</h3>
            <p class="address"><el-icon><Location /></el-icon> {{ space.address }}</p>
            <div class="card-meta">
              <span class="price">¥{{ space.price }}/时</span>
              <span class="rating"><el-icon><Star /></el-icon> {{ space.rating }}</span>
            </div>
            <div class="card-owner">
              <img :src="space.ownerAvatar" alt="owner" />
              <span>{{ space.ownerName }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Add/Edit Dialog -->
    <el-dialog v-model="showAddDialog" :title="editingSpace ? '编辑车位' : '添加车位'" width="640px">
      <el-form :model="spaceForm" label-position="top">
        <el-form-item label="车位名称">
          <el-input v-model="spaceForm.title" placeholder="请输入车位名称" />
        </el-form-item>
        <div class="form-row">
          <el-form-item label="所属车位主" style="flex: 1">
            <el-select v-model="spaceForm.ownerId" placeholder="选择车位主" style="width: 100%">
              <el-option label="王先生" :value="1" />
              <el-option label="李女士" :value="2" />
              <el-option label="张先生" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item label="收费标准 (元/小时)" style="flex: 1">
            <el-input-number v-model="spaceForm.price" :min="1" :max="100" style="width: 100%" />
          </el-form-item>
        </div>
        <el-form-item label="详细地址">
          <el-input v-model="spaceForm.address" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="车位描述">
          <el-input v-model="spaceForm.description" type="textarea" :rows="3" placeholder="描述车位特点..." />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="spaceForm.status">
            <el-radio :label="1">可预约</el-radio>
            <el-radio :label="0">已下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Download, Grid, CircleCheck, Timer, Warning, Location, Star, List, Edit, Delete } from '@element-plus/icons-vue'

const searchKeyword = ref('')
const statusFilter = ref('')
const regionFilter = ref('')
const viewMode = ref('table')
const showAddDialog = ref(false)
const editingSpace = ref(null)

const stats = reactive({ total: 328, available: 186, renting: 98, pending: 12 })

const spaces = ref([
  { id: 1, title: '朝阳区建国路88号地下停车场', address: '北京市朝阳区建国路88号', price: 8, status: 1, orderCount: 128, rating: 4.8, ownerName: '王先生', ownerAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=owner1' },
  { id: 2, title: '海淀区中关村科技园停车场', address: '北京市海淀区中关村大街1号', price: 10, status: 2, orderCount: 86, rating: 4.6, ownerName: '李女士', ownerAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=owner2' },
  { id: 3, title: '西城区金融街购物中心停车场', address: '北京市西城区金融街7号', price: 12, status: 1, orderCount: 65, rating: 4.9, ownerName: '张先生', ownerAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=owner3' },
  { id: 4, title: '东城区王府井百货停车场', address: '北京市东城区王府井大街255号', price: 15, status: 3, orderCount: 0, rating: 0, ownerName: '赵女士', ownerAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=owner4' },
  { id: 5, title: '丰台区万达广场停车场', address: '北京市丰台区马家堡路1号', price: 6, status: 0, orderCount: 42, rating: 4.5, ownerName: '刘先生', ownerAvatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=owner5' }
])

const spaceForm = reactive({
  title: '',
  ownerId: '',
  price: 10,
  address: '',
  description: '',
  status: 1
})

const filteredSpaces = computed(() => {
  let result = spaces.value
  if (searchKeyword.value) {
    result = result.filter(s => s.title.includes(searchKeyword.value) || s.address.includes(searchKeyword.value))
  }
  if (statusFilter.value !== '') {
    result = result.filter(s => s.status === statusFilter.value)
  }
  return result
})

const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'success', 2: 'warning', 3: 'danger' }
  return types[status]
}

const getStatusText = (status) => {
  const texts = { 0: '已下架', 1: '可预约', 2: '出租中', 3: '待审核' }
  return texts[status]
}

const getStatusClass = (status) => {
  const classes = { 0: 'offline', 1: 'available', 2: 'renting', 3: 'pending' }
  return classes[status]
}

const handleExport = () => {
  ElMessage.success('导出中...')
}

const handleEdit = (space) => {
  editingSpace.value = space
  Object.assign(spaceForm, space)
  showAddDialog.value = true
}

const handleApprove = (space) => {
  space.status = 1
  ElMessage.success('审核通过')
}

const handleReject = (space) => {
  ElMessageBox.prompt('请输入拒绝原因', '拒绝审核', { type: 'warning' }).then(({ value }) => {
    space.status = 0
    ElMessage.success('已拒绝')
  })
}

const handleDelete = (space) => {
  ElMessageBox.confirm(`确定要删除车位 ${space.title} 吗？`, '提示', { type: 'warning' }).then(() => {
    const index = spaces.value.findIndex(s => s.id === space.id)
    spaces.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  ElMessage.success(editingSpace.value ? '修改成功' : '添加成功')
  showAddDialog.value = false
  editingSpace.value = null
}
</script>

<style lang="scss" scoped>
.space-manage-page {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  
  h1 {
    font-size: 24px;
    color: #fff;
  }
  
  .header-actions {
    display: flex;
    gap: 12px;
  }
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
  
  .stat-info {
    .stat-value {
      display: block;
      font-size: 28px;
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
  margin-bottom: 20px;
  
  .filter-left {
    display: flex;
    gap: 12px;
  }
}

.table-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 20px;
}

.space-cell {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .space-image {
    width: 80px;
    height: 50px;
    border-radius: 8px;
    object-fit: cover;
  }
  
  .space-info {
    .space-name {
      display: block;
      color: #fff;
      font-weight: 600;
      margin-bottom: 4px;
    }
    
    .space-address {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 12px;
      color: rgba(255, 255, 255, 0.5);
      
      .el-icon {
        color: #00d4ff;
      }
    }
  }
}

.owner-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  
  img {
    width: 28px;
    height: 28px;
    border-radius: 6px;
  }
  
  span {
    color: rgba(255, 255, 255, 0.8);
    font-size: 13px;
  }
}

.price {
  color: #00d4ff;
  font-weight: 600;
}

.rating {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #f59e0b;
}

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid rgba(0, 212, 255, 0.1);
  
  .total-info {
    color: rgba(255, 255, 255, 0.5);
  }
}

.space-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.space-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s;
  
  &:hover {
    border-color: rgba(0, 212, 255, 0.3);
    transform: translateY(-4px);
    
    .card-actions {
      opacity: 1;
    }
  }
  
  .card-image {
    position: relative;
    height: 140px;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .card-status {
      position: absolute;
      top: 12px;
      left: 12px;
      padding: 4px 12px;
      border-radius: 20px;
      font-size: 12px;
      font-weight: 600;
      color: #fff;
      
      &.available { background: rgba(16, 185, 129, 0.9); }
      &.renting { background: rgba(245, 158, 11, 0.9); }
      &.offline { background: rgba(107, 114, 128, 0.9); }
      &.pending { background: rgba(239, 68, 68, 0.9); }
    }
    
    .card-actions {
      position: absolute;
      top: 12px;
      right: 12px;
      display: flex;
      gap: 8px;
      opacity: 0;
      transition: opacity 0.3s;
    }
  }
  
  .card-content {
    padding: 16px;
    
    h3 {
      font-size: 14px;
      color: #fff;
      margin-bottom: 8px;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
    
    .address {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 12px;
      color: rgba(255, 255, 255, 0.5);
      margin-bottom: 12px;
      
      .el-icon {
        color: #00d4ff;
      }
    }
    
    .card-meta {
      display: flex;
      justify-content: space-between;
      margin-bottom: 12px;
      
      .price {
        font-size: 18px;
        font-weight: 700;
      }
      
      .rating {
        font-size: 14px;
      }
    }
    
    .card-owner {
      display: flex;
      align-items: center;
      gap: 8px;
      padding-top: 12px;
      border-top: 1px solid rgba(0, 212, 255, 0.1);
      
      img {
        width: 24px;
        height: 24px;
        border-radius: 6px;
      }
      
      span {
        font-size: 12px;
        color: rgba(255, 255, 255, 0.6);
      }
    }
  }
}

.form-row {
  display: flex;
  gap: 16px;
}

:deep(.el-table) {
  background: transparent;
  
  th.el-table__cell {
    background: rgba(0, 212, 255, 0.1);
    color: #00d4ff;
    border-bottom: 1px solid rgba(0, 212, 255, 0.2);
  }
  
  td.el-table__cell {
    background: transparent;
    border-bottom: 1px solid rgba(0, 212, 255, 0.1);
  }
  
  tr:hover td {
    background: rgba(0, 212, 255, 0.05) !important;
  }
}

:deep(.el-input__wrapper), :deep(.el-select__wrapper) {
  background: rgba(0, 212, 255, 0.05);
  border: 1px solid rgba(0, 212, 255, 0.2);
  box-shadow: none;
}

:deep(.el-dialog) {
  background: rgba(19, 26, 53, 0.98);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 20px;
}

:deep(.el-radio-button__inner) {
  background: rgba(0, 212, 255, 0.05);
  border-color: rgba(0, 212, 255, 0.2);
}
</style>
