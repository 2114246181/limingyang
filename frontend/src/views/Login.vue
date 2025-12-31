<template>
  <div class="login-page">
    <div class="bg-particles"></div>
    <div class="login-container">
      <div class="login-left">
        <div class="brand">
          <div class="logo-icon">🚗</div>
          <h1>智慧停车</h1>
          <p>Smart Parking System</p>
        </div>
        <div class="features">
          <div class="feature-item">
            <div class="feature-icon">🔍</div>
            <div class="feature-text">
              <h4>智能搜索</h4>
              <p>快速找到附近空闲车位</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">📍</div>
            <div class="feature-text">
              <h4>实时定位</h4>
              <p>精准导航到目标车位</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">💳</div>
            <div class="feature-text">
              <h4>便捷支付</h4>
              <p>多种支付方式一键完成</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">📊</div>
            <div class="feature-text">
              <h4>数据分析</h4>
              <p>可视化收益统计报表</p>
            </div>
          </div>
        </div>
      </div>
      <div class="login-right">
        <div class="login-card">
          <h2>欢迎回来</h2>
          <p class="subtitle">登录您的账户继续使用</p>
          <el-form :model="form" :rules="rules" ref="formRef" class="login-form">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="请输入用户名" size="large">
                <template #prefix><el-icon><User /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" show-password>
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </el-form-item>
            <div class="form-options">
              <el-checkbox v-model="remember">记住我</el-checkbox>
              <a href="#" class="forgot-link">忘记密码？</a>
            </div>
            <el-button type="primary" size="large" @click="handleLogin" :loading="loading" class="login-btn">
              登 录
            </el-button>
            <div class="register-link">
              还没有账号？<router-link to="/register">立即注册</router-link>
            </div>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const remember = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  
  loading.value = true
  try {
    const data = await userStore.login(form.username, form.password)
    
    // 获取用户角色，兼容多种数据结构
    const userRole = data?.user?.role ?? data?.role ?? null
    const isAdmin = form.username === 'admin' || userRole === 2
    
    ElMessage.success('登录成功')
    
    // 延迟跳转确保消息显示和状态更新
    setTimeout(() => {
      if (isAdmin) {
        window.location.href = '/admin'
      } else {
        window.location.href = '/'
      }
    }, 500)
  } catch (error) {
    console.error('Login error:', error)
    ElMessage.error(error.message || '登录失败')
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  background: #0a0e27;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.bg-particles {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 80%, rgba(0, 212, 255, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(124, 58, 237, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 40% 40%, rgba(0, 212, 255, 0.05) 0%, transparent 30%);
}

.login-container {
  display: flex;
  width: 1000px;
  min-height: 600px;
  background: rgba(19, 26, 53, 0.8);
  border-radius: 24px;
  border: 1px solid rgba(0, 212, 255, 0.2);
  backdrop-filter: blur(20px);
  overflow: hidden;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.5);
  position: relative;
  z-index: 1;
}

.login-left {
  flex: 1;
  padding: 60px 50px;
  background: linear-gradient(135deg, rgba(0, 212, 255, 0.1) 0%, rgba(124, 58, 237, 0.1) 100%);
  display: flex;
  flex-direction: column;
}

.brand {
  margin-bottom: 50px;
  
  .logo-icon {
    font-size: 48px;
    margin-bottom: 16px;
  }
  
  h1 {
    font-size: 32px;
    font-weight: 700;
    background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    margin-bottom: 8px;
  }
  
  p {
    color: rgba(255, 255, 255, 0.5);
    font-size: 14px;
    letter-spacing: 2px;
  }
}

.features {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border-radius: 12px;
  transition: all 0.3s;
  
  &:hover {
    background: rgba(0, 212, 255, 0.1);
  }
  
  .feature-icon {
    width: 48px;
    height: 48px;
    background: linear-gradient(135deg, rgba(0, 212, 255, 0.2) 0%, rgba(124, 58, 237, 0.2) 100%);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20px;
  }
  
  .feature-text {
    h4 {
      color: #fff;
      font-size: 16px;
      margin-bottom: 4px;
    }
    p {
      color: rgba(255, 255, 255, 0.5);
      font-size: 13px;
    }
  }
}

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.login-card {
  width: 100%;
  max-width: 360px;
  
  h2 {
    font-size: 28px;
    font-weight: 700;
    color: #fff;
    margin-bottom: 8px;
  }
  
  .subtitle {
    color: rgba(255, 255, 255, 0.5);
    margin-bottom: 32px;
  }
}

.login-form {
  :deep(.el-input__wrapper) {
    background: rgba(255, 255, 255, 0.05);
    border: 1px solid rgba(0, 212, 255, 0.2);
    border-radius: 12px;
    box-shadow: none;
    padding: 4px 12px;
    
    &:hover, &.is-focus {
      border-color: #00d4ff;
      box-shadow: 0 0 20px rgba(0, 212, 255, 0.2);
    }
  }
  
  :deep(.el-input__inner) {
    color: #fff;
    
    &::placeholder {
      color: rgba(255, 255, 255, 0.4);
    }
  }
  
  :deep(.el-input__prefix) {
    color: #00d4ff;
  }
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  
  :deep(.el-checkbox__label) {
    color: rgba(255, 255, 255, 0.6);
  }
  
  .forgot-link {
    color: #00d4ff;
    text-decoration: none;
    font-size: 14px;
    
    &:hover {
      text-decoration: underline;
    }
  }
}

.login-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
  border: none;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 10px 30px rgba(0, 212, 255, 0.4);
  }
}

.register-link {
  text-align: center;
  margin-top: 24px;
  color: rgba(255, 255, 255, 0.5);
  
  a {
    color: #00d4ff;
    text-decoration: none;
    font-weight: 600;
    
    &:hover {
      text-decoration: underline;
    }
  }
}
</style>
