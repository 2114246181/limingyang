import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/register', name: 'Register', component: () => import('../views/Register.vue') },
  { path: '/payment', name: 'Payment', component: () => import('../views/Payment.vue') },
  { path: '/checkin', name: 'CheckIn', component: () => import('../views/user/CheckIn.vue') },
  {
    path: '/',
    component: () => import('../layouts/UserLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('../views/Home.vue') },
      { path: 'map', name: 'Map', component: () => import('../views/Map.vue') },
      { path: 'space/:id', name: 'SpaceDetail', component: () => import('../views/SpaceDetail.vue') },
      { path: 'my-orders', name: 'MyOrders', component: () => import('../views/user/MyOrders.vue') },
      { path: 'my-spaces', name: 'MySpaces', component: () => import('../views/owner/MySpaces.vue') },
      { path: 'publish-space', name: 'PublishSpace', component: () => import('../views/owner/PublishSpace.vue') },
      { path: 'owner-orders', name: 'OwnerOrders', component: () => import('../views/owner/OwnerOrders.vue') },
      { path: 'income', name: 'Income', component: () => import('../views/owner/Income.vue') },
      { path: 'wallet', name: 'Wallet', component: () => import('../views/Wallet.vue') },
      { path: 'messages', name: 'Messages', component: () => import('../views/Messages.vue') },
      { path: 'profile', name: 'Profile', component: () => import('../views/Profile.vue') },
      { path: 'settings', name: 'Settings', component: () => import('../views/Settings.vue') },
      { path: 'help', name: 'Help', component: () => import('../views/Help.vue') }
    ]
  },
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    children: [
      { path: '', name: 'Dashboard', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'users', name: 'UserManage', component: () => import('../views/admin/UserManage.vue') },
      { path: 'spaces', name: 'SpaceManage', component: () => import('../views/admin/SpaceManage.vue') },
      { path: 'orders', name: 'OrderManage', component: () => import('../views/admin/OrderManage.vue') },
      { path: 'feedback', name: 'FeedbackManage', component: () => import('../views/admin/FeedbackManage.vue') },
      { path: 'performance', name: 'PerformanceManage', component: () => import('../views/admin/PerformanceManage.vue') },
      { path: 'config', name: 'SystemConfig', component: () => import('../views/admin/SystemConfig.vue') },
      { path: 'logs', name: 'LogManage', component: () => import('../views/admin/LogManage.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && to.path !== '/register' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
