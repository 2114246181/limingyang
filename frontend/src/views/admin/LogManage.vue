<template>
  <div class="log-manage">
    <div class="page-header">
      <h1>操作日志</h1>
      <p>查看系统操作记录和审计日志</p>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-select v-model="filterType" placeholder="操作类型" clearable style="width: 150px">
        <el-option label="全部" value="" />
        <el-option label="登录" value="login" />
        <el-option label="用户管理" value="user" />
        <el-option label="车位管理" value="space" />
        <el-option label="订单管理" value="order" />
        <el-option label="系统配置" value="config" />
      </el-select>
      <el-date-picker v-model="dateRange" type="daterange" range-separator="至" 
                      start-placeholder="开始日期" end-placeholder="结束日期" />
      <el-input v-model="searchKeyword" placeholder="搜索操作人/内容" clearable style="width: 200px">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" @click="loadLogs">
        <el-icon><Search /></el-icon> 查询
      </el-button>
      <el-button @click="exportLogs">
        <el-icon><Download /></el-icon> 导出
      </el-button>
    </div>

    <!-- 日志列表 -->
    <div class="log-table">
      <el-table :data="logs" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="operator" label="操作人" width="120">
          <template #default="{ row }">
            <div class="operator-info">
              <img :src="'https://api.dicebear.com/7.x/avataaars/svg?seed=' + row.operator" alt="" />
              <span>{{ row.operator }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="操作类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)" size="small">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="action" label="操作内容" min-width="200" />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <el-pagination background layout="total, prev, pager, next, sizes" 
                     :total="total" :page-size="pageSize" v-model:current-page="pageNum"
                     :page-sizes="[10, 20, 50, 100]" @current-change="loadLogs" @size-change="handleSizeChange" />
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="showDetailDialog" title="日志详情" width="600px" class="detail-dialog">
      <div class="detail-content" v-if="currentLog">
        <div class="detail-item">
          <span class="label">日志ID</span>
          <span class="value">{{ currentLog.id }}</span>
        </div>
        <div class="detail-item">
          <span class="label">操作人</span>
          <span class="value">{{ currentLog.operator }}</span>
        </div>
        <div class="detail-item">
          <span class="label">操作类型</span>
          <span class="value">{{ getTypeText(currentLog.type) }}</span>
        </div>
        <div class="detail-item">
          <span class="label">操作内容</span>
          <span class="value">{{ currentLog.action }}</span>
        </div>
        <div class="detail-item">
          <span class="label">IP地址</span>
          <span class="value">{{ currentLog.ip }}</span>
        </div>
        <div class="detail-item">
          <span class="label">浏览器</span>
          <span class="value">{{ currentLog.browser }}</span>
        </div>
        <div class="detail-item">
          <span class="label">操作系统</span>
          <span class="value">{{ currentLog.os }}</span>
        </div>
        <div class="detail-item">
          <span class="label">操作时间</span>
          <span class="value">{{ currentLog.createTime }}</span>
        </div>
        <div class="detail-item" v-if="currentLog.detail">
          <span class="label">详细信息</span>
          <pre class="value detail-json">{{ currentLog.detail }}</pre>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Download } from '@element-plus/icons-vue'

const loading = ref(false)
const filterType = ref('')
const dateRange = ref([])
const searchKeyword = ref('')
const pageNum = ref(1)
const pageSize = ref(20)
const total = ref(0)
const showDetailDialog = ref(false)
const currentLog = ref(null)

// 模拟日志数据
const logs = ref([
  { id: 1001, operator: 'admin', type: 'login', action: '管理员登录系统', ip: '192.168.1.100', browser: 'Chrome 120', os: 'Windows 10', status: 1, createTime: '2024-12-30 09:00:15' },
  { id: 1002, operator: 'admin', type: 'user', action: '禁用用户账号 [张三]', ip: '192.168.1.100', browser: 'Chrome 120', os: 'Windows 10', status: 1, createTime: '2024-12-30 09:15:30' },
  { id: 1003, operator: 'admin', type: 'space', action: '审核通过车位 [阳光花园A区12号]', ip: '192.168.1.100', browser: 'Chrome 120', os: 'Windows 10', status: 1, createTime: '2024-12-30 09:20:45' },
  { id: 1004, operator: 'admin', type: 'order', action: '处理退款申请 [订单号: PK20241230001]', ip: '192.168.1.100', browser: 'Chrome 120', os: 'Windows 10', status: 1, createTime: '2024-12-30 10:05:00' },
  { id: 1005, operator: 'admin', type: 'config', action: '修改系统配置 [平台手续费率: 10% -> 8%]', ip: '192.168.1.100', browser: 'Chrome 120', os: 'Windows 10', status: 1, createTime: '2024-12-30 10:30:20' },
  { id: 1006, operator: 'admin', type: 'space', action: '拒绝车位申请 [万达广场B区]', ip: '192.168.1.100', browser: 'Chrome 120', os: 'Windows 10', status: 1, createTime: '2024-12-30 11:00:00', detail: '拒绝原因: 车位照片不清晰' },
  { id: 1007, operator: 'admin', type: 'user', action: '重置用户密码 [李四]', ip: '192.168.1.100', browser: 'Chrome 120', os: 'Windows 10', status: 1, createTime: '2024-12-30 11:30:15' },
  { id: 1008, operator: 'admin', type: 'login', action: '管理员退出登录', ip: '192.168.1.100', browser: 'Chrome 120', os: 'Windows 10', status: 1, createTime: '2024-12-30 12:00:00' },
  { id: 1009, operator: 'admin', type: 'login', action: '管理员登录系统', ip: '192.168.1.101', browser: 'Chrome 120', os: 'Windows 10', status: 1, createTime: '2024-12-30 14:00:00' },
  { id: 1010, operator: 'admin', type: 'order', action: '强制取消订单 [订单号: PK20241230005]', ip: '192.168.1.101', browser: 'Chrome 120', os: 'Windows 10', status: 1, createTime: '2024-12-30 14:30:00' }
])

total.value = logs.value.length

const getTypeTag = (type) => {
  const tags = { login: '', user: 'warning', space: 'success', order: 'primary', config: 'danger' }
  return tags[type] || 'info'
}

const getTypeText = (type) => {
  const texts = { login: '登录', user: '用户管理', space: '车位管理', order: '订单管理', config: '系统配置' }
  return texts[type] || type
}

const loadLogs = () => {
  loading.value = true
  setTimeout(() => { loading.value = false }, 500)
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadLogs()
}

const viewDetail = (row) => {
  currentLog.value = row
  showDetailDialog.value = true
}

const exportLogs = () => {
  ElMessage.success('日志导出成功')
}

onMounted(() => { loadLogs() })
</script>

<style lang="scss" scoped>
.log-manage { padding: 0 20px; }

.page-header {
  margin-bottom: 24px;
  h1 { font-size: 24px; color: #fff; margin-bottom: 8px; }
  p { color: rgba(255, 255, 255, 0.5); }
}

.filter-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  padding: 20px;
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 16px;
  flex-wrap: wrap;
}

.log-table {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 16px;
  overflow: hidden;
  
  :deep(.el-table) {
    background: transparent;
    --el-table-bg-color: transparent;
    --el-table-tr-bg-color: transparent;
    --el-table-header-bg-color: rgba(0, 212, 255, 0.05);
    --el-table-row-hover-bg-color: rgba(0, 212, 255, 0.1);
    --el-table-border-color: rgba(0, 212, 255, 0.1);
    
    th, td { border-color: rgba(0, 212, 255, 0.1); }
    th { color: rgba(255, 255, 255, 0.7); font-weight: 600; }
    td { color: rgba(255, 255, 255, 0.8); }
  }
}

.operator-info {
  display: flex;
  align-items: center;
  gap: 8px;
  img { width: 28px; height: 28px; border-radius: 6px; }
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding: 16px;
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 16px;
}

:deep(.el-dialog) {
  background: rgba(19, 26, 53, 0.98);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 20px;
  .el-dialog__header { border-bottom: 1px solid rgba(0, 212, 255, 0.1); }
  .el-dialog__title { color: #fff; }
}

.detail-content {
  .detail-item {
    display: flex;
    padding: 12px 0;
    border-bottom: 1px solid rgba(0, 212, 255, 0.1);
    
    &:last-child { border-bottom: none; }
    
    .label {
      width: 100px;
      color: rgba(255, 255, 255, 0.5);
      flex-shrink: 0;
    }
    .value { color: #fff; flex: 1; }
    .detail-json {
      background: rgba(0, 0, 0, 0.3);
      padding: 12px;
      border-radius: 8px;
      font-size: 12px;
      overflow-x: auto;
    }
  }
}
</style>
