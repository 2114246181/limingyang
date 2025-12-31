# 私家车位预约管理系统

基于 Spring Boot + Vue3 + Element Plus 的私家车位共享预约平台。

## 功能模块

### 用户端
- **车主功能**: 车位信息管理、订单管理、收益管理、车位状态监控
- **用户功能**: 账号注册/登录、车位搜索、预约管理、支付管理、使用反馈

### 管理员端
- **平台管理**: 用户管理、车位审核、订单监管、数据监控
- **核心模块**: 车位共享管理、预约匹配、交易支付、消息通知

## 技术栈

### 后端
- Spring Boot 2.7
- MyBatis-Plus
- Spring Security + JWT
- MySQL 8.0

### 前端
- Vue 3 + Vite
- Pinia
- Vue Router
- Element Plus

## 快速开始

### 1. 数据库初始化
```sql
-- 执行 backend/src/main/resources/db/schema.sql
```

### 2. 后端启动
```bash
cd backend
# 修改 application.yml 中的数据库配置
mvn spring-boot:run
```

### 3. 前端启动
```bash
cd frontend
npm install
npm run dev
```

### 4. 访问
- 前端: http://localhost:5173
- 后端: http://localhost:8080

### 默认账号
- 管理员: admin / admin123

## 项目结构

```
parking-reservation-system/
├── backend/                 # Spring Boot 后端
│   └── src/main/java/com/parking/
│       ├── controller/      # 控制器
│       ├── service/         # 业务逻辑
│       ├── mapper/          # 数据访问
│       ├── entity/          # 实体类
│       ├── config/          # 配置类
│       └── common/          # 公共类
└── frontend/                # Vue3 前端
    └── src/
        ├── views/           # 页面组件
        ├── layouts/         # 布局组件
        ├── stores/          # Pinia 状态
        ├── router/          # 路由配置
        └── utils/           # 工具类
```
