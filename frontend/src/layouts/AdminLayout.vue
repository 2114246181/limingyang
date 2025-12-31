<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="sidebar-header">
        <div class="logo">
          <span class="logo-icon">🚗</span>
          <span class="logo-text">智慧停车</span>
        </div>
        <span class="logo-badge">Admin</span>
      </div>
      
      <nav class="sidebar-nav">
        <div class="nav-section">
          <span class="nav-title">概览</span>
          <router-link to="/admin" class="nav-item" :class="{ active: $route.path === '/admin' }">
            <el-icon><DataAnalysis /></el-icon>
            <span>数据看板</span>
          </router-link>
        </div>
        
        <div class="nav-section">
          <span class="nav-title">管理</span>
          <router-link to="/admin/users" class="nav-item" :class="{ active: $route.path === '/admin/users' }">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </router-link>
          <router-link to="/admin/spaces" class="nav-item" :class="{ active: $route.path === '/admin/spaces' }">
            <el-icon><Location /></el-icon>
            <span>车位审核</span>
          </router-link>
          <router-link to="/admin/orders" class="nav-item" :class="{ active: $route.path === '/admin/orders' }">
            <el-icon><Document /></el-icon>
            <span>订单监管</span>
          </router-link>
          <router-link to="/admin/feedback" class="nav-item" :class="{ active: $route.path === '/admin/feedback' }">
            <el-icon><ChatDotSquare /></el-icon>
            <span>意见反馈</span>
          </router-link>
          <router-link to="/admin/performance" class="nav-item" :class="{ active: $route.path === '/admin/performance' }">
            <el-icon><CircleCheck /></el-icon>
            <span>履约保障</span>
          </router-link>
        </div>
        
        <div class="nav-section">
          <span class="nav-title">系统</span>
          <router-link to="/admin/config" class="nav-item" :class="{ active: $route.path === '/admin/config' }">
            <el-icon><Setting /></el-icon>
            <span>系统配置</span>
          </router-link>
          <router-link to="/admin/logs" class="nav-item" :class="{ active: $route.path === '/admin/logs' }">
            <el-icon><Document /></el-icon>
            <span>操作日志</span>
          </router-link>
        </div>
      </nav>
      
      <div class="sidebar-footer">
        <div class="user-card">
          <img src="https://api.dicebear.com/7.x/avataaars/svg?seed=admin" alt="avatar" class="user-avatar" />
          <div class="user-info">
            <span class="user-name">管理员</span>
            <span class="user-role">超级管理员</span>
          </div>
        </div>
      </div>
    </aside>
    
    <div class="main-wrapper">
      <header class="header">
        <div class="header-left">
          <div class="breadcrumb">
            <span>控制台</span>
            <el-icon><ArrowRight /></el-icon>
            <span>{{ currentPageTitle }}</span>
          </div>
        </div>
        <div class="header-right">
          <div class="header-search">
            <el-icon><Search /></el-icon>
            <input type="text" placeholder="搜索..." />
          </div>
          <div class="header-actions">
            <div class="action-btn">
              <el-badge :value="3" :max="99">
                <el-icon><Bell /></el-icon>
              </el-badge>
            </div>
            <div class="action-btn">
              <el-icon><Setting /></el-icon>
            </div>
          </div>
          <el-dropdown @command="handleCommand">
            <div class="user-dropdown">
              <img src="https://api.dicebear.com/7.x/avataaars/svg?seed=admin" alt="avatar" />
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="home">返回前台</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { DataAnalysis, User, Location, Document, Setting, ArrowRight, Search, Bell, ArrowDown, ChatDotSquare, CircleCheck } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const pageMap = {
  '/admin': '数据看板',
  '/admin/users': '用户管理',
  '/admin/spaces': '车位审核',
  '/admin/orders': '订单监管',
  '/admin/feedback': '意见反馈',
  '/admin/performance': '履约保障',
  '/admin/config': '系统配置',
  '/admin/logs': '操作日志'
}

const currentPageTitle = computed(() => pageMap[route.path] || '控制台')

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (cmd === 'home') {
    router.push('/')
  }
}
</script>

<style lang="scss" scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #0a0e27;
}

.sidebar {
  width: 260px;
  background: rgba(19, 26, 53, 0.95);
  border-right: 1px solid rgba(0, 212, 255, 0.1);
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 100;
}

.sidebar-header {
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-bottom: 1px solid rgba(0, 212, 255, 0.1);
  
  .logo {
    display: flex;
    align-items: center;
    gap: 10px;
    
    .logo-icon {
      font-size: 28px;
    }
    
    .logo-text {
      font-size: 18px;
      font-weight: 700;
      background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }
  
  .logo-badge {
    background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
    padding: 4px 10px;
    border-radius: 6px;
    font-size: 11px;
    font-weight: 600;
    color: #fff;
  }
}

.sidebar-nav {
  flex: 1;
  padding: 20px 16px;
  overflow-y: auto;
}

.nav-section {
  margin-bottom: 24px;
  
  .nav-title {
    display: block;
    font-size: 11px;
    font-weight: 600;
    color: rgba(255, 255, 255, 0.4);
    text-transform: uppercase;
    letter-spacing: 1px;
    padding: 0 12px;
    margin-bottom: 12px;
  }
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 12px;
  color: rgba(255, 255, 255, 0.6);
  text-decoration: none;
  margin-bottom: 4px;
  transition: all 0.3s;
  
  .el-icon {
    font-size: 18px;
  }
  
  &:hover {
    color: #fff;
    background: rgba(0, 212, 255, 0.1);
  }
  
  &.active {
    color: #00d4ff;
    background: rgba(0, 212, 255, 0.15);
    
    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 50%;
      transform: translateY(-50%);
      width: 3px;
      height: 24px;
      background: #00d4ff;
      border-radius: 0 3px 3px 0;
    }
  }
}

.sidebar-footer {
  padding: 20px;
  border-top: 1px solid rgba(0, 212, 255, 0.1);
}

.user-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 212, 255, 0.05);
  border-radius: 12px;
  
  .user-avatar {
    width: 40px;
    height: 40px;
    border-radius: 10px;
  }
  
  .user-info {
    .user-name {
      display: block;
      color: #fff;
      font-weight: 600;
      font-size: 14px;
    }
    
    .user-role {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.main-wrapper {
  flex: 1;
  margin-left: 260px;
  display: flex;
  flex-direction: column;
}

.header {
  height: 72px;
  background: rgba(19, 26, 53, 0.8);
  border-bottom: 1px solid rgba(0, 212, 255, 0.1);
  backdrop-filter: blur(20px);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  position: sticky;
  top: 0;
  z-index: 50;
}

.header-left {
  .breadcrumb {
    display: flex;
    align-items: center;
    gap: 8px;
    color: rgba(255, 255, 255, 0.5);
    font-size: 14px;
    
    .el-icon {
      font-size: 12px;
    }
    
    span:last-child {
      color: #fff;
    }
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-search {
  display: flex;
  align-items: center;
  gap: 10px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(0, 212, 255, 0.15);
  border-radius: 10px;
  padding: 10px 16px;
  
  .el-icon {
    color: rgba(255, 255, 255, 0.4);
  }
  
  input {
    background: none;
    border: none;
    outline: none;
    color: #fff;
    width: 200px;
    
    &::placeholder {
      color: rgba(255, 255, 255, 0.3);
    }
  }
}

.header-actions {
  display: flex;
  gap: 8px;
  
  .action-btn {
    width: 40px;
    height: 40px;
    border-radius: 10px;
    background: rgba(255, 255, 255, 0.05);
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.3s;
    
    .el-icon {
      font-size: 18px;
      color: rgba(255, 255, 255, 0.6);
    }
    
    &:hover {
      background: rgba(0, 212, 255, 0.1);
      
      .el-icon {
        color: #00d4ff;
      }
    }
  }
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  
  img {
    width: 36px;
    height: 36px;
    border-radius: 10px;
  }
  
  .el-icon {
    color: rgba(255, 255, 255, 0.5);
  }
}

.main-content {
  flex: 1;
  padding: 32px;
  background: #0a0e27;
}
</style>
