<template>
  <div class="settings-page">
    <div class="page-header">
      <h1>账户设置</h1>
      <p>管理您的账户安全和偏好设置</p>
    </div>

    <div class="settings-grid">
      <!-- Security Settings -->
      <div class="settings-card">
        <div class="card-header">
          <div class="card-icon security">
            <el-icon><Lock /></el-icon>
          </div>
          <div class="card-title">
            <h3>安全设置</h3>
            <p>保护您的账户安全</p>
          </div>
        </div>
        <div class="settings-list">
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-name">登录密码</span>
              <span class="setting-desc">定期更换密码可以保护账户安全</span>
            </div>
            <el-button type="primary" plain size="small" @click="showPasswordDialog = true">修改</el-button>
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-name">手机绑定</span>
              <span class="setting-desc">已绑定: 138****8888</span>
            </div>
            <el-button type="primary" plain size="small">更换</el-button>
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-name">邮箱绑定</span>
              <span class="setting-desc">未绑定</span>
            </div>
            <el-button type="primary" plain size="small">绑定</el-button>
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-name">两步验证</span>
              <span class="setting-desc">增强账户安全性</span>
            </div>
            <el-switch v-model="twoFactorAuth" />
          </div>
        </div>
      </div>

      <!-- Notification Settings -->
      <div class="settings-card">
        <div class="card-header">
          <div class="card-icon notification">
            <el-icon><Bell /></el-icon>
          </div>
          <div class="card-title">
            <h3>通知设置</h3>
            <p>管理消息推送偏好</p>
          </div>
        </div>
        <div class="settings-list">
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-name">订单通知</span>
              <span class="setting-desc">订单状态变更时通知</span>
            </div>
            <el-switch v-model="notifications.order" />
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-name">系统消息</span>
              <span class="setting-desc">接收系统公告和活动信息</span>
            </div>
            <el-switch v-model="notifications.system" />
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-name">营销推送</span>
              <span class="setting-desc">接收优惠活动和促销信息</span>
            </div>
            <el-switch v-model="notifications.marketing" />
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-name">邮件通知</span>
              <span class="setting-desc">通过邮件接收重要通知</span>
            </div>
            <el-switch v-model="notifications.email" />
          </div>
        </div>
      </div>

      <!-- Privacy Settings -->
      <div class="settings-card">
        <div class="card-header">
          <div class="card-icon privacy">
            <el-icon><View /></el-icon>
          </div>
          <div class="card-title">
            <h3>隐私设置</h3>
            <p>控制您的信息可见性</p>
          </div>
        </div>
        <div class="settings-list">
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-name">显示真实姓名</span>
              <span class="setting-desc">在订单中显示您的真实姓名</span>
            </div>
            <el-switch v-model="privacy.showRealName" />
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-name">显示手机号</span>
              <span class="setting-desc">允许车位主联系您</span>
            </div>
            <el-switch v-model="privacy.showPhone" />
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-name">位置服务</span>
              <span class="setting-desc">允许获取位置以推荐附近车位</span>
            </div>
            <el-switch v-model="privacy.location" />
          </div>
        </div>
      </div>

      <!-- Preference Settings -->
      <div class="settings-card">
        <div class="card-header">
          <div class="card-icon preference">
            <el-icon><Setting /></el-icon>
          </div>
          <div class="card-title">
            <h3>偏好设置</h3>
            <p>个性化您的使用体验</p>
          </div>
        </div>
        <div class="settings-list">
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-name">语言</span>
              <span class="setting-desc">选择界面显示语言</span>
            </div>
            <el-select v-model="preferences.language" size="small" style="width: 120px">
              <el-option label="简体中文" value="zh-CN" />
              <el-option label="English" value="en-US" />
            </el-select>
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-name">主题模式</span>
              <span class="setting-desc">选择界面主题风格</span>
            </div>
            <el-select v-model="preferences.theme" size="small" style="width: 120px">
              <el-option label="深色模式" value="dark" />
              <el-option label="浅色模式" value="light" />
              <el-option label="跟随系统" value="auto" />
            </el-select>
          </div>
          <div class="setting-item">
            <div class="setting-info">
              <span class="setting-name">默认支付方式</span>
              <span class="setting-desc">设置首选支付方式</span>
            </div>
            <el-select v-model="preferences.payment" size="small" style="width: 120px">
              <el-option label="微信支付" value="wechat" />
              <el-option label="支付宝" value="alipay" />
              <el-option label="余额支付" value="balance" />
            </el-select>
          </div>
        </div>
      </div>
    </div>

    <!-- Danger Zone -->
    <div class="danger-zone">
      <h3>危险操作</h3>
      <div class="danger-actions">
        <div class="danger-item">
          <div class="danger-info">
            <span class="danger-name">清除缓存</span>
            <span class="danger-desc">清除本地缓存数据</span>
          </div>
          <el-button type="warning" plain size="small">清除</el-button>
        </div>
        <div class="danger-item">
          <div class="danger-info">
            <span class="danger-name">注销账户</span>
            <span class="danger-desc">永久删除您的账户和所有数据</span>
          </div>
          <el-button type="danger" plain size="small">注销</el-button>
        </div>
      </div>
    </div>

    <!-- Password Dialog -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="480px" class="tech-dialog">
      <el-form :model="passwordForm" label-position="top">
        <el-form-item label="当前密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入当前密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Lock, Bell, View, Setting } from '@element-plus/icons-vue'

const showPasswordDialog = ref(false)
const twoFactorAuth = ref(false)

const notifications = reactive({
  order: true,
  system: true,
  marketing: false,
  email: true
})

const privacy = reactive({
  showRealName: true,
  showPhone: true,
  location: true
})

const preferences = reactive({
  language: 'zh-CN',
  theme: 'dark',
  payment: 'wechat'
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const handleChangePassword = () => {
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  ElMessage.success('密码修改成功')
  showPasswordDialog.value = false
}
</script>

<style lang="scss" scoped>
.settings-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 32px;
  
  h1 {
    font-size: 28px;
    color: #fff;
    margin-bottom: 8px;
  }
  
  p {
    color: rgba(255, 255, 255, 0.5);
  }
}

.settings-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
  margin-bottom: 32px;
}

.settings-card {
  background: rgba(19, 26, 53, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 20px;
  padding: 24px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid rgba(0, 212, 255, 0.1);
  
  .card-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .el-icon {
      font-size: 22px;
      color: #fff;
    }
    
    &.security {
      background: linear-gradient(135deg, #00d4ff 0%, #0099cc 100%);
    }
    
    &.notification {
      background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
    }
    
    &.privacy {
      background: linear-gradient(135deg, #10b981 0%, #059669 100%);
    }
    
    &.preference {
      background: linear-gradient(135deg, #7c3aed 0%, #5b21b6 100%);
    }
  }
  
  .card-title {
    h3 {
      font-size: 18px;
      color: #fff;
      margin-bottom: 4px;
    }
    
    p {
      font-size: 13px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.settings-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.setting-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: rgba(0, 212, 255, 0.03);
  border-radius: 12px;
  
  .setting-info {
    .setting-name {
      display: block;
      color: #fff;
      font-size: 14px;
      margin-bottom: 4px;
    }
    
    .setting-desc {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.4);
    }
  }
}

.danger-zone {
  background: rgba(239, 68, 68, 0.05);
  border: 1px solid rgba(239, 68, 68, 0.2);
  border-radius: 20px;
  padding: 24px;
  
  h3 {
    color: #ef4444;
    font-size: 16px;
    margin-bottom: 20px;
  }
}

.danger-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.danger-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: rgba(239, 68, 68, 0.05);
  border-radius: 12px;
  
  .danger-info {
    .danger-name {
      display: block;
      color: #fff;
      font-size: 14px;
      margin-bottom: 4px;
    }
    
    .danger-desc {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.4);
    }
  }
}

:deep(.el-switch.is-checked .el-switch__core) {
  background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
  border-color: #00d4ff;
}

:deep(.el-dialog) {
  background: rgba(19, 26, 53, 0.98);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 20px;
}

:deep(.el-select) {
  .el-input__wrapper {
    background: rgba(0, 212, 255, 0.05);
    border: 1px solid rgba(0, 212, 255, 0.2);
    box-shadow: none;
  }
}

@media (max-width: 768px) {
  .settings-grid {
    grid-template-columns: 1fr;
  }
}
</style>
