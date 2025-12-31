<template>
  <div class="user-manage-page">
    <div class="page-header">
      <h1>用户管理</h1>
      <el-button type="primary" @click="showAddDialog = true">
        <el-icon><Plus /></el-icon> 添加用户
      </el-button>
    </div>

    <!-- Stats Cards -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #00d4ff 0%, #0099cc 100%)">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.total }}</span>
          <span class="stat-label">总用户数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #10b981 0%, #059669 100%)">
          <el-icon><UserFilled /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.active }}</span>
          <span class="stat-label">活跃用户</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #7c3aed 0%, #5b21b6 100%)">
          <el-icon><Avatar /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.owners }}</span>
          <span class="stat-label">车位主</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%)">
          <el-icon><TrendCharts /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">+{{ stats.newToday }}</span>
          <span class="stat-label">今日新增</span>
        </div>
      </div>
    </div>

    <!-- Filter & Search -->
    <div class="filter-bar">
      <div class="filter-left">
        <el-input v-model="searchKeyword" placeholder="搜索用户名/手机号" prefix-icon="Search" style="width: 240px" />
        <el-select v-model="roleFilter" placeholder="用户角色" style="width: 140px">
          <el-option label="全部" value="" />
          <el-option label="普通用户" :value="0" />
          <el-option label="车位主" :value="1" />
          <el-option label="管理员" :value="2" />
        </el-select>
        <el-select v-model="statusFilter" placeholder="状态" style="width: 120px">
          <el-option label="全部" value="" />
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </div>
      <div class="filter-right">
        <el-button plain><el-icon><Download /></el-icon> 导出</el-button>
        <el-button plain><el-icon><Refresh /></el-icon> 刷新</el-button>
      </div>
    </div>

    <!-- Users Table -->
    <div class="table-card">
      <el-table :data="filteredUsers" style="width: 100%">
        <el-table-column type="selection" width="50" />
        <el-table-column label="用户信息" min-width="220">
          <template #default="{ row }">
            <div class="user-cell">
              <img :src="row.avatar" alt="avatar" class="user-avatar" />
              <div class="user-info">
                <span class="username">{{ row.username }}</span>
                <span class="phone">{{ row.phone }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="120">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.role)" effect="dark" size="small">
              {{ getRoleText(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="余额" width="120">
          <template #default="{ row }">
            <span class="balance">¥{{ row.balance }}</span>
          </template>
        </el-table-column>
        <el-table-column label="订单数" width="100">
          <template #default="{ row }">
            <span>{{ row.orderCount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="160">
          <template #default="{ row }">
            <span class="time">{{ row.createTime }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link size="small" @click="handleDetail(row)">详情</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <el-checkbox v-model="selectAll">全选</el-checkbox>
        <el-button size="small" plain :disabled="!hasSelection">批量禁用</el-button>
        <el-button size="small" plain type="danger" :disabled="!hasSelection">批量删除</el-button>
        <div class="pagination">
          <el-pagination background layout="total, prev, pager, next" :total="users.length" :page-size="10" />
        </div>
      </div>
    </div>

    <!-- Add/Edit Dialog -->
    <el-dialog v-model="showAddDialog" :title="editingUser ? '编辑用户' : '添加用户'" width="520px">
      <el-form :model="userForm" label-position="top">
        <el-form-item label="用户名">
          <el-input v-model="userForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="密码" v-if="!editingUser">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="角色">
          <el-radio-group v-model="userForm.role">
            <el-radio :label="0">普通用户</el-radio>
            <el-radio :label="1">车位主</el-radio>
            <el-radio :label="2">管理员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="userForm.status" :active-value="1" :inactive-value="0" active-text="正常" inactive-text="禁用" />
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
import { Plus, User, UserFilled, Avatar, TrendCharts, Download, Refresh } from '@element-plus/icons-vue'

const searchKeyword = ref('')
const roleFilter = ref('')
const statusFilter = ref('')
const showAddDialog = ref(false)
const editingUser = ref(null)
const selectAll = ref(false)
const hasSelection = ref(false)

const stats = reactive({ total: 1256, active: 892, owners: 156, newToday: 23 })

const users = ref([
  { id: 1, username: 'zhangsan', phone: '138****8888', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user1', role: 0, balance: 280.50, orderCount: 15, createTime: '2024-12-01 10:30', status: 1 },
  { id: 2, username: 'lisi', phone: '139****6666', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user2', role: 1, balance: 1580.00, orderCount: 8, createTime: '2024-11-15 14:20', status: 1 },
  { id: 3, username: 'wangwu', phone: '137****5555', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user3', role: 0, balance: 50.00, orderCount: 3, createTime: '2024-12-20 09:15', status: 1 },
  { id: 4, username: 'zhaoliu', phone: '136****4444', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=user4', role: 1, balance: 3200.00, orderCount: 45, createTime: '2024-10-08 16:45', status: 0 },
  { id: 5, username: 'admin', phone: '135****3333', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=admin', role: 2, balance: 0, orderCount: 0, createTime: '2024-01-01 00:00', status: 1 }
])

const userForm = reactive({
  username: '',
  phone: '',
  password: '',
  role: 0,
  status: 1
})

const filteredUsers = computed(() => {
  let result = users.value
  if (searchKeyword.value) {
    result = result.filter(u => u.username.includes(searchKeyword.value) || u.phone.includes(searchKeyword.value))
  }
  if (roleFilter.value !== '') {
    result = result.filter(u => u.role === roleFilter.value)
  }
  if (statusFilter.value !== '') {
    result = result.filter(u => u.status === statusFilter.value)
  }
  return result
})

const getRoleType = (role) => {
  const types = { 0: 'info', 1: 'success', 2: 'danger' }
  return types[role]
}

const getRoleText = (role) => {
  const texts = { 0: '普通用户', 1: '车位主', 2: '管理员' }
  return texts[role]
}

const handleStatusChange = (user) => {
  ElMessage.success(`用户 ${user.username} 状态已更新`)
}

const handleEdit = (user) => {
  editingUser.value = user
  Object.assign(userForm, user)
  showAddDialog.value = true
}

const handleDetail = (user) => {
  ElMessage.info('查看用户详情')
}

const handleDelete = (user) => {
  ElMessageBox.confirm(`确定要删除用户 ${user.username} 吗？`, '提示', { type: 'warning' }).then(() => {
    const index = users.value.findIndex(u => u.id === user.id)
    users.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  ElMessage.success(editingUser.value ? '修改成功' : '添加成功')
  showAddDialog.value = false
  editingUser.value = null
}
</script>

<style lang="scss" scoped>
.user-manage-page {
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
  
  .filter-right {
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

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .user-avatar {
    width: 40px;
    height: 40px;
    border-radius: 10px;
  }
  
  .user-info {
    .username {
      display: block;
      color: #fff;
      font-weight: 600;
    }
    
    .phone {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.balance {
  color: #00d4ff;
  font-weight: 600;
}

.time {
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
}

.table-footer {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid rgba(0, 212, 255, 0.1);
  
  .pagination {
    margin-left: auto;
  }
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

:deep(.el-switch.is-checked .el-switch__core) {
  background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
  border-color: #00d4ff;
}
</style>
