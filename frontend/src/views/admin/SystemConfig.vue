<template>
  <div class="system-config-page">
    <div class="page-header">
      <h1>系统配置</h1>
      <el-button type="primary" @click="handleSaveAll">
        <el-icon><Check /></el-icon> 保存所有配置
      </el-button>
    </div>

    <div class="config-grid">
      <!-- Basic Settings -->
      <div class="config-card">
        <div class="card-header">
          <div class="card-icon" style="background: linear-gradient(135deg, #00d4ff 0%, #0099cc 100%)">
            <el-icon><Setting /></el-icon>
          </div>
          <div class="card-title">
            <h3>基础设置</h3>
            <p>系统基本信息配置</p>
          </div>
        </div>
        <div class="config-form">
          <div class="form-item">
            <label>系统名称</label>
            <el-input v-model="config.siteName" placeholder="请输入系统名称" />
          </div>
          <div class="form-item">
            <label>系统Logo</label>
            <div class="logo-upload">
              <img src="https://via.placeholder.com/80" alt="logo" />
              <el-button size="small">更换Logo</el-button>
            </div>
          </div>
          <div class="form-item">
            <label>联系电话</label>
            <el-input v-model="config.contactPhone" placeholder="请输入联系电话" />
          </div>
          <div class="form-item">
            <label>联系邮箱</label>
            <el-input v-model="config.contactEmail" placeholder="请输入联系邮箱" />
          </div>
          <div class="form-item">
            <label>系统公告</label>
            <el-input v-model="config.announcement" type="textarea" :rows="3" placeholder="请输入系统公告" />
          </div>
        </div>
      </div>

      <!-- Fee Settings -->
      <div class="config-card">
        <div class="card-header">
          <div class="card-icon" style="background: linear-gradient(135deg, #10b981 0%, #059669 100%)">
            <el-icon><Wallet /></el-icon>
          </div>
          <div class="card-title">
            <h3>费用设置</h3>
            <p>平台收费相关配置</p>
          </div>
        </div>
        <div class="config-form">
          <div class="form-item">
            <label>平台服务费率 (%)</label>
            <el-input-number v-model="config.serviceFeeRate" :min="0" :max="30" :precision="1" style="width: 100%" />
          </div>
          <div class="form-item">
            <label>最低提现金额 (元)</label>
            <el-input-number v-model="config.minWithdraw" :min="1" :max="1000" style="width: 100%" />
          </div>
          <div class="form-item">
            <label>提现手续费率 (%)</label>
            <el-input-number v-model="config.withdrawFeeRate" :min="0" :max="10" :precision="1" style="width: 100%" />
          </div>
          <div class="form-item">
            <label>订单超时时间 (分钟)</label>
            <el-input-number v-model="config.orderTimeout" :min="5" :max="60" style="width: 100%" />
          </div>
          <div class="form-item">
            <label>免费取消时间 (分钟)</label>
            <el-input-number v-model="config.freeCancelTime" :min="0" :max="60" style="width: 100%" />
          </div>
        </div>
      </div>

      <!-- Notification Settings -->
      <div class="config-card">
        <div class="card-header">
          <div class="card-icon" style="background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%)">
            <el-icon><Bell /></el-icon>
          </div>
          <div class="card-title">
            <h3>通知设置</h3>
            <p>消息推送相关配置</p>
          </div>
        </div>
        <div class="config-form">
          <div class="form-item switch-item">
            <div class="switch-info">
              <span class="switch-label">短信通知</span>
              <span class="switch-desc">开启后将通过短信发送重要通知</span>
            </div>
            <el-switch v-model="config.smsEnabled" />
          </div>
          <div class="form-item switch-item">
            <div class="switch-info">
              <span class="switch-label">邮件通知</span>
              <span class="switch-desc">开启后将通过邮件发送重要通知</span>
            </div>
            <el-switch v-model="config.emailEnabled" />
          </div>
          <div class="form-item switch-item">
            <div class="switch-info">
              <span class="switch-label">微信推送</span>
              <span class="switch-desc">开启后将通过微信公众号推送通知</span>
            </div>
            <el-switch v-model="config.wechatEnabled" />
          </div>
          <div class="form-item switch-item">
            <div class="switch-info">
              <span class="switch-label">订单提醒</span>
              <span class="switch-desc">订单状态变更时发送提醒</span>
            </div>
            <el-switch v-model="config.orderReminder" />
          </div>
        </div>
      </div>

      <!-- Security Settings -->
      <div class="config-card">
        <div class="card-header">
          <div class="card-icon" style="background: linear-gradient(135deg, #7c3aed 0%, #5b21b6 100%)">
            <el-icon><Lock /></el-icon>
          </div>
          <div class="card-title">
            <h3>安全设置</h3>
            <p>系统安全相关配置</p>
          </div>
        </div>
        <div class="config-form">
          <div class="form-item switch-item">
            <div class="switch-info">
              <span class="switch-label">注册验证码</span>
              <span class="switch-desc">注册时需要输入验证码</span>
            </div>
            <el-switch v-model="config.registerCaptcha" />
          </div>
          <div class="form-item switch-item">
            <div class="switch-info">
              <span class="switch-label">登录验证码</span>
              <span class="switch-desc">登录时需要输入验证码</span>
            </div>
            <el-switch v-model="config.loginCaptcha" />
          </div>
          <div class="form-item">
            <label>登录失败锁定次数</label>
            <el-input-number v-model="config.loginFailLock" :min="3" :max="10" style="width: 100%" />
          </div>
          <div class="form-item">
            <label>Token有效期 (小时)</label>
            <el-input-number v-model="config.tokenExpire" :min="1" :max="168" style="width: 100%" />
          </div>
          <div class="form-item switch-item">
            <div class="switch-info">
              <span class="switch-label">车位审核</span>
              <span class="switch-desc">新发布的车位需要管理员审核</span>
            </div>
            <el-switch v-model="config.spaceAudit" />
          </div>
        </div>
      </div>

      <!-- Map Settings -->
      <div class="config-card">
        <div class="card-header">
          <div class="card-icon" style="background: linear-gradient(135deg, #ec4899 0%, #be185d 100%)">
            <el-icon><Location /></el-icon>
          </div>
          <div class="card-title">
            <h3>地图设置</h3>
            <p>地图服务相关配置</p>
          </div>
        </div>
        <div class="config-form">
          <div class="form-item">
            <label>地图服务商</label>
            <el-select v-model="config.mapProvider" style="width: 100%">
              <el-option label="高德地图" value="amap" />
              <el-option label="百度地图" value="bmap" />
              <el-option label="腾讯地图" value="tmap" />
            </el-select>
          </div>
          <div class="form-item">
            <label>API Key</label>
            <el-input v-model="config.mapApiKey" placeholder="请输入地图API Key" show-password />
          </div>
          <div class="form-item">
            <label>默认城市</label>
            <el-input v-model="config.defaultCity" placeholder="请输入默认城市" />
          </div>
          <div class="form-item">
            <label>搜索半径 (公里)</label>
            <el-input-number v-model="config.searchRadius" :min="1" :max="50" style="width: 100%" />
          </div>
        </div>
      </div>

      <!-- Payment Settings -->
      <div class="config-card">
        <div class="card-header">
          <div class="card-icon" style="background: linear-gradient(135deg, #06b6d4 0%, #0891b2 100%)">
            <el-icon><CreditCard /></el-icon>
          </div>
          <div class="card-title">
            <h3>支付设置</h3>
            <p>支付渠道相关配置</p>
          </div>
        </div>
        <div class="config-form">
          <div class="form-item switch-item">
            <div class="switch-info">
              <span class="switch-label">微信支付</span>
              <span class="switch-desc">启用微信支付渠道</span>
            </div>
            <el-switch v-model="config.wechatPay" />
          </div>
          <div class="form-item switch-item">
            <div class="switch-info">
              <span class="switch-label">支付宝</span>
              <span class="switch-desc">启用支付宝支付渠道</span>
            </div>
            <el-switch v-model="config.alipay" />
          </div>
          <div class="form-item switch-item">
            <div class="switch-info">
              <span class="switch-label">余额支付</span>
              <span class="switch-desc">启用账户余额支付</span>
            </div>
            <el-switch v-model="config.balancePay" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Check, Setting, Wallet, Bell, Lock, Location, CreditCard } from '@element-plus/icons-vue'

const config = reactive({
  // Basic
  siteName: '智慧停车管理系统',
  contactPhone: '400-888-8888',
  contactEmail: 'support@parking.com',
  announcement: '欢迎使用智慧停车系统，祝您使用愉快！',
  
  // Fee
  serviceFeeRate: 5,
  minWithdraw: 10,
  withdrawFeeRate: 0,
  orderTimeout: 15,
  freeCancelTime: 30,
  
  // Notification
  smsEnabled: true,
  emailEnabled: true,
  wechatEnabled: true,
  orderReminder: true,
  
  // Security
  registerCaptcha: true,
  loginCaptcha: false,
  loginFailLock: 5,
  tokenExpire: 24,
  spaceAudit: true,
  
  // Map
  mapProvider: 'amap',
  mapApiKey: '',
  defaultCity: '北京市',
  searchRadius: 5,
  
  // Payment
  wechatPay: true,
  alipay: true,
  balancePay: true
})

const handleSaveAll = () => {
  ElMessage.success('配置保存成功')
}
</script>

<style lang="scss" scoped>
.system-config-page {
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

.config-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
}

.config-card {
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

.config-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-item {
  label {
    display: block;
    color: rgba(255, 255, 255, 0.7);
    font-size: 13px;
    margin-bottom: 8px;
  }
  
  &.switch-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    background: rgba(0, 212, 255, 0.03);
    border-radius: 12px;
    
    .switch-info {
      .switch-label {
        display: block;
        color: #fff;
        font-size: 14px;
        margin-bottom: 4px;
      }
      
      .switch-desc {
        font-size: 12px;
        color: rgba(255, 255, 255, 0.4);
      }
    }
  }
}

.logo-upload {
  display: flex;
  align-items: center;
  gap: 16px;
  
  img {
    width: 80px;
    height: 80px;
    border-radius: 12px;
    object-fit: cover;
    border: 1px solid rgba(0, 212, 255, 0.2);
  }
}

:deep(.el-input__wrapper), :deep(.el-select__wrapper), :deep(.el-textarea__inner) {
  background: rgba(0, 212, 255, 0.05);
  border: 1px solid rgba(0, 212, 255, 0.2);
  box-shadow: none;
}

:deep(.el-input-number) {
  .el-input__wrapper {
    background: rgba(0, 212, 255, 0.05);
    border: 1px solid rgba(0, 212, 255, 0.2);
    box-shadow: none;
  }
}

:deep(.el-switch.is-checked .el-switch__core) {
  background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
  border-color: #00d4ff;
}

@media (max-width: 1200px) {
  .config-grid {
    grid-template-columns: 1fr;
  }
}
</style>
