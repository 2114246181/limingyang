<template>
  <div class="register-page">
    <div class="bg-particles"></div>
    <div class="register-container">
      <div class="register-card">
        <div class="card-header">
          <router-link to="/login" class="back-btn">
            <el-icon><ArrowLeft /></el-icon>
          </router-link>
          <div class="logo">🚗</div>
          <h2>创建账户</h2>
          <p>加入智慧停车，开启便捷生活</p>
        </div>
        
        <el-form :model="form" :rules="rules" ref="formRef" class="register-form">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名" size="large">
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password>
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="phone">
            <el-input v-model="form.phone" placeholder="手机号" size="large">
              <template #prefix><el-icon><Phone /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="email">
            <el-input v-model="form.email" placeholder="邮箱（选填）" size="large">
              <template #prefix><el-icon><Message /></el-icon></template>
            </el-input>
          </el-form-item>
          
          <div class="role-select">
            <p class="role-label">选择您的身份</p>
            <div class="role-options">
              <div class="role-option" :class="{ active: form.role === 0 }" @click="form.role = 0">
                <div class="role-icon">🚙</div>
                <div class="role-info">
                  <h4>车位需求方</h4>
                  <p>寻找并预约车位</p>
                </div>
              </div>
              <div class="role-option" :class="{ active: form.role === 1 }" @click="form.role = 1">
                <div class="role-icon">🏠</div>
                <div class="role-info">
                  <h4>车位供给方</h4>
                  <p>发布并出租车位</p>
                </div>
              </div>
            </div>
          </div>
          
          <el-button type="primary" size="large" @click="handleRegister" :loading="loading" class="register-btn">
            立即注册
          </el-button>
          
          <div class="login-link">
            已有账号？<router-link to="/login">立即登录</router-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { User, Lock, Phone, Message, ArrowLeft } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '', phone: '', email: '', role: 0 })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

const handleRegister = async () => {
  try {
    await formRef.value.validate()
  } catch {
    return // 校验失败直接返回
  }
  
  loading.value = true
  try {
    await userStore.register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    ElMessage.error(error.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.register-page {
  min-height: 100vh;
  background: #0a0e27;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  position: relative;
}

.bg-particles {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 80%, rgba(0, 212, 255, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(124, 58, 237, 0.1) 0%, transparent 50%);
}

.register-container {
  position: relative;
  z-index: 1;
}

.register-card {
  width: 480px;
  background: rgba(19, 26, 53, 0.9);
  border-radius: 24px;
  border: 1px solid rgba(0, 212, 255, 0.2);
  padding: 40px;
  backdrop-filter: blur(20px);
}

.card-header {
  text-align: center;
  margin-bottom: 32px;
  position: relative;
  
  .back-btn {
    position: absolute;
    left: 0;
    top: 0;
    width: 40px;
    height: 40px;
    border-radius: 12px;
    background: rgba(0, 212, 255, 0.1);
    display: flex;
    align-items: center;
    justify-content: center;
    color: #00d4ff;
    transition: all 0.3s;
    
    &:hover {
      background: rgba(0, 212, 255, 0.2);
    }
  }
  
  .logo {
    font-size: 48px;
    margin-bottom: 16px;
  }
  
  h2 {
    font-size: 28px;
    color: #fff;
    margin-bottom: 8px;
  }
  
  p {
    color: rgba(255, 255, 255, 0.5);
  }
}

.register-form {
  :deep(.el-input__wrapper) {
    background: rgba(255, 255, 255, 0.05);
    border: 1px solid rgba(0, 212, 255, 0.2);
    border-radius: 12px;
    box-shadow: none;
    padding: 4px 12px;
    
    &:hover, &.is-focus {
      border-color: #00d4ff;
    }
  }
  
  :deep(.el-input__inner) {
    color: #fff;
  }
  
  :deep(.el-input__prefix) {
    color: #00d4ff;
  }
}

.role-select {
  margin-bottom: 24px;
  
  .role-label {
    color: rgba(255, 255, 255, 0.7);
    margin-bottom: 12px;
    font-size: 14px;
  }
}

.role-options {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.role-option {
  padding: 20px;
  border-radius: 16px;
  border: 2px solid rgba(0, 212, 255, 0.2);
  background: rgba(0, 212, 255, 0.05);
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
  
  &:hover {
    border-color: rgba(0, 212, 255, 0.4);
  }
  
  &.active {
    border-color: #00d4ff;
    background: rgba(0, 212, 255, 0.15);
    box-shadow: 0 0 20px rgba(0, 212, 255, 0.2);
  }
  
  .role-icon {
    font-size: 32px;
    margin-bottom: 12px;
  }
  
  .role-info {
    h4 {
      color: #fff;
      font-size: 15px;
      margin-bottom: 4px;
    }
    p {
      color: rgba(255, 255, 255, 0.5);
      font-size: 12px;
    }
  }
}

.register-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
  border: none;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 10px 30px rgba(0, 212, 255, 0.4);
  }
}

.login-link {
  text-align: center;
  margin-top: 24px;
  color: rgba(255, 255, 255, 0.5);
  
  a {
    color: #00d4ff;
    text-decoration: none;
    font-weight: 600;
  }
}
</style>
