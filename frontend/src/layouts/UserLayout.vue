<template>
  <div class="user-layout">
    <header class="header">
      <div class="header-left">
        <router-link to="/" class="logo">
          <span class="logo-icon">🚗</span>
          <span class="logo-text">智慧停车</span>
        </router-link>
        <nav class="nav-menu">
          <router-link to="/" class="nav-item" :class="{ active: $route.path === '/' }">
            <el-icon><HomeFilled /></el-icon>首页
          </router-link>
          <router-link to="/map" class="nav-item" :class="{ active: $route.path === '/map' }">
            <el-icon><Location /></el-icon>地图找车位
          </router-link>
          <!-- 普通用户菜单 -->
          <template v-if="user?.role === 0">
            <router-link to="/my-orders" class="nav-item" :class="{ active: $route.path === '/my-orders' }">
              <el-icon><Document /></el-icon>我的预约
            </router-link>
          </template>
          <!-- 车位主菜单 -->
          <template v-if="user?.role === 1">
            <router-link to="/my-orders" class="nav-item" :class="{ active: $route.path === '/my-orders' }">
              <el-icon><Document /></el-icon>我的预约
            </router-link>
            <div class="nav-divider"></div>
            <router-link to="/publish-space" class="nav-item owner-item" :class="{ active: $route.path === '/publish-space' }">
              <el-icon><Plus /></el-icon>发布车位
            </router-link>
            <router-link to="/my-spaces" class="nav-item owner-item" :class="{ active: $route.path === '/my-spaces' }">
              <el-icon><Grid /></el-icon>我的车位
            </router-link>
            <router-link to="/owner-orders" class="nav-item owner-item" :class="{ active: $route.path === '/owner-orders' }">
              <el-icon><List /></el-icon>车位订单
            </router-link>
            <router-link to="/income" class="nav-item owner-item" :class="{ active: $route.path === '/income' }">
              <el-icon><Wallet /></el-icon>收益中心
            </router-link>
          </template>
          <!-- 管理员快捷入口 -->
          <template v-if="user?.role === 2">
            <router-link to="/admin" class="nav-item admin-item" :class="{ active: $route.path.startsWith('/admin') }">
              <el-icon><Setting /></el-icon>管理后台
            </router-link>
          </template>
        </nav>
      </div>
      <div class="header-right">
        <div class="search-box">
          <el-icon><Search /></el-icon>
          <input type="text" placeholder="搜索车位..." v-model="searchKeyword" @keyup.enter="handleSearch" />
        </div>
        <div class="notification" @click="$router.push('/messages')">
          <el-badge :value="unreadCount" :hidden="!unreadCount">
            <el-icon><Bell /></el-icon>
          </el-badge>
        </div>
        <el-dropdown @command="handleCommand">
          <div class="user-avatar">
            <img :src="user?.avatar || 'https://api.dicebear.com/7.x/avataaars/svg?seed=' + user?.username" alt="avatar" />
            <span>{{ user?.username || '用户' }}</span>
            <el-icon><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>个人中心
              </el-dropdown-item>
              <el-dropdown-item command="wallet">
                <el-icon><Wallet /></el-icon>我的钱包
              </el-dropdown-item>
              <el-dropdown-item command="help">
                <el-icon><QuestionFilled /></el-icon>帮助中心
              </el-dropdown-item>
              <el-dropdown-item command="settings">
                <el-icon><Setting /></el-icon>账户设置
              </el-dropdown-item>
              <el-dropdown-item v-if="user?.role === 2" command="admin" divided>
                <el-icon><Monitor /></el-icon>管理后台
              </el-dropdown-item>
              <el-dropdown-item command="logout" :divided="user?.role !== 2">
                <el-icon><SwitchButton /></el-icon>退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>
    <main class="main-content">
      <router-view />
    </main>
    <footer class="footer">
      <div class="footer-content">
        <div class="footer-brand">
          <span class="logo-icon">🚗</span>
          <span>智慧停车 Smart Parking</span>
        </div>
        <div class="footer-links">
          <a href="#">关于我们</a>
          <a href="#">服务条款</a>
          <a href="#">隐私政策</a>
          <a href="#">帮助中心</a>
        </div>
        <div class="footer-copyright">
          © 2024 智慧停车. All rights reserved.
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { HomeFilled, Location, Document, Grid, List, Wallet, Search, Bell, ArrowDown, User, Setting, SwitchButton, Monitor, QuestionFilled, Plus } from '@element-plus/icons-vue'
import request from '../utils/request'

const router = useRouter()
const userStore = useUserStore()
const user = ref(null)
const unreadCount = ref(0)
const searchKeyword = ref('')

onMounted(async () => {
  user.value = await userStore.getInfo()
  try {
    const res = await request.get('/message/unread')
    unreadCount.value = res.data
  } catch (e) {}
})

const handleSearch = () => {
  router.push({ path: '/', query: { keyword: searchKeyword.value } })
}

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'wallet') {
    router.push('/wallet')
  } else if (cmd === 'settings') {
    router.push('/settings')
  } else if (cmd === 'admin') {
    router.push('/admin')
  } else if (cmd === 'help') {
    router.push('/help')
  }
}
</script>

<style lang="scss" scoped>
.user-layout {
  min-height: 100vh;
  background: #0a0e27;
  display: flex;
  flex-direction: column;
}

.header {
  height: 72px;
  background: rgba(19, 26, 53, 0.95);
  border-bottom: 1px solid rgba(0, 212, 255, 0.1);
  backdrop-filter: blur(20px);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 48px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  text-decoration: none;
  
  .logo-icon {
    font-size: 28px;
  }
  
  .logo-text {
    font-size: 20px;
    font-weight: 700;
    background: linear-gradient(135deg, #00d4ff 0%, #7c3aed 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
  }
}

.nav-menu {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-divider {
  width: 1px;
  height: 24px;
  background: rgba(0, 212, 255, 0.2);
  margin: 0 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 18px;
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.7);
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s;
  
  &:hover {
    color: #fff;
    background: rgba(0, 212, 255, 0.1);
  }
  
  &.active {
    color: #00d4ff;
    background: rgba(0, 212, 255, 0.15);
  }
  
  // 车位主专属菜单样式
  &.owner-item {
    color: rgba(168, 85, 247, 0.8);
    
    &:hover {
      color: #a855f7;
      background: rgba(168, 85, 247, 0.1);
    }
    
    &.active {
      color: #a855f7;
      background: rgba(168, 85, 247, 0.15);
    }
  }
  
  // 管理员专属菜单样式
  &.admin-item {
    color: rgba(245, 158, 11, 0.8);
    
    &:hover {
      color: #f59e0b;
      background: rgba(245, 158, 11, 0.1);
    }
    
    &.active {
      color: #f59e0b;
      background: rgba(245, 158, 11, 0.15);
    }
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 10px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 12px;
  padding: 10px 16px;
  
  .el-icon {
    color: rgba(255, 255, 255, 0.5);
  }
  
  input {
    background: none;
    border: none;
    outline: none;
    color: #fff;
    width: 200px;
    
    &::placeholder {
      color: rgba(255, 255, 255, 0.4);
    }
  }
}

.notification {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.05);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  
  .el-icon {
    font-size: 20px;
    color: rgba(255, 255, 255, 0.7);
  }
  
  &:hover {
    background: rgba(0, 212, 255, 0.1);
    .el-icon {
      color: #00d4ff;
    }
  }
}

.user-avatar {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 12px 6px 6px;
  border-radius: 12px;
  transition: all 0.3s;
  
  &:hover {
    background: rgba(255, 255, 255, 0.05);
  }
  
  img {
    width: 36px;
    height: 36px;
    border-radius: 10px;
    object-fit: cover;
  }
  
  span {
    color: #fff;
    font-size: 14px;
  }
  
  .el-icon {
    color: rgba(255, 255, 255, 0.5);
  }
}

.main-content {
  flex: 1;
  padding: 32px 40px;
}

.footer {
  background: rgba(19, 26, 53, 0.8);
  border-top: 1px solid rgba(0, 212, 255, 0.1);
  padding: 40px;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}

.footer-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  color: rgba(255, 255, 255, 0.7);
  
  .logo-icon {
    font-size: 24px;
  }
}

.footer-links {
  display: flex;
  gap: 32px;
  
  a {
    color: rgba(255, 255, 255, 0.5);
    text-decoration: none;
    font-size: 14px;
    
    &:hover {
      color: #00d4ff;
    }
  }
}

.footer-copyright {
  color: rgba(255, 255, 255, 0.3);
  font-size: 13px;
}
</style>
