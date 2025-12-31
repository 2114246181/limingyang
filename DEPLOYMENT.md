# 私家车位预约管理系统 - 部署指南

## 一、环境要求

### 必需软件
| 软件 | 版本要求 | 说明 |
|------|---------|------|
| JDK | 1.8+ | 后端运行环境 |
| Maven | 3.6+ | 后端构建工具 |
| Node.js | 16+ | 前端运行环境 |
| MySQL | 5.7+ / 8.0 | 数据库 |

### 验证安装
```bash
# 检查 Java
java -version

# 检查 Maven
mvn -version

# 检查 Node.js
node -v
npm -v

# 检查 MySQL
mysql --version
```

---

## 二、数据库配置

### 1. 创建数据库
```sql
-- 登录 MySQL
mysql -u root -p

-- 创建数据库
CREATE DATABASE IF NOT EXISTS parking_reservation 
DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 初始化表结构
```bash
# 方式一：命令行导入
mysql -u root -p parking_reservation < backend/src/main/resources/db/schema.sql

# 方式二：MySQL 客户端执行 schema.sql 文件内容
```

### 3. 验证数据库
```sql
USE parking_reservation;
SHOW TABLES;
-- 应显示: t_user, t_parking_space, t_order, t_payment, t_income, t_message, t_feedback, t_system_config
```

---

## 三、后端配置

### 1. 修改数据库连接
编辑 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/parking_reservation?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root          # 修改为你的 MySQL 用户名
    password: 123456        # 修改为你的 MySQL 密码
```

### 2. 其他可选配置
```yaml
server:
  port: 8080              # 后端端口，可按需修改

jwt:
  secret: your-secret-key # JWT 密钥，生产环境建议修改
  expiration: 86400000    # Token 有效期（毫秒），默认24小时
```

### 3. 启动后端
```bash
cd backend

# 方式一：Maven 直接运行
mvn spring-boot:run

# 方式二：打包后运行
mvn clean package -DskipTests
java -jar target/parking-reservation-0.0.1-SNAPSHOT.jar
```

### 4. 验证后端
访问 http://localhost:8080/api/user/info 应返回 401（未授权），说明后端正常运行。

---

## 四、前端配置

### 1. 安装依赖
```bash
cd frontend
npm install
```

### 2. 配置后端地址
编辑 `frontend/vite.config.js`：

```javascript
export default defineConfig({
  server: {
    port: 5173,           // 前端端口
    proxy: {
      '/api': {
        target: 'http://localhost:8080',  // 后端地址
        changeOrigin: true
      }
    }
  }
})
```

### 3. 启动前端
```bash
# 开发模式
npm run dev

# 生产构建
npm run build
```

### 4. 验证前端
访问 http://localhost:5173 应显示登录页面。

---

## 五、默认账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | 123456 | 系统管理后台 |
| 测试用户 | test | 123456 | 普通用户功能 |

> 如需创建新账号，可通过注册页面注册，或直接在数据库插入。

---

## 六、常见问题

### Q1: 数据库连接失败
```
错误: Communications link failure
```
**解决方案**:
1. 确认 MySQL 服务已启动
2. 检查 `application.yml` 中的数据库地址、用户名、密码
3. 确认数据库 `parking_reservation` 已创建

### Q2: 端口被占用
```
错误: Port 8080 was already in use
```
**解决方案**:
```bash
# Windows - 查找并关闭占用端口的进程
netstat -ano | findstr :8080
taskkill /PID <进程ID> /F

# Linux/Mac
lsof -i :8080
kill -9 <进程ID>
```

### Q3: Maven 下载依赖慢
**解决方案**: 配置阿里云镜像，编辑 `~/.m2/settings.xml`：
```xml
<mirrors>
  <mirror>
    <id>aliyun</id>
    <mirrorOf>central</mirrorOf>
    <url>https://maven.aliyun.com/repository/central</url>
  </mirror>
</mirrors>
```

### Q4: npm 安装依赖慢
**解决方案**: 使用淘宝镜像
```bash
npm config set registry https://registry.npmmirror.com
npm install
```

### Q5: 前端页面空白或报错
**解决方案**:
1. 确认后端已启动且运行正常
2. 检查浏览器控制台错误信息
3. 清除浏览器缓存后刷新

### Q6: 登录后跳转异常
**解决方案**: 清除浏览器 localStorage 后重新登录
```javascript
// 浏览器控制台执行
localStorage.clear()
```

---

## 七、生产部署

### 1. 后端打包
```bash
cd backend
mvn clean package -DskipTests
# 生成 target/parking-reservation-0.0.1-SNAPSHOT.jar
```

### 2. 前端打包
```bash
cd frontend
npm run build
# 生成 dist/ 目录
```

### 3. Nginx 配置示例
```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端静态文件
    location / {
        root /path/to/frontend/dist;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    # API 代理到后端
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### 4. 后端服务化运行
```bash
# Linux 后台运行
nohup java -jar parking-reservation-0.0.1-SNAPSHOT.jar > app.log 2>&1 &

# 或使用 systemd 服务
```

---

## 八、项目结构

```
parking-reservation-system/
├── backend/                          # 后端项目
│   ├── src/main/java/com/parking/
│   │   ├── controller/               # API 控制器
│   │   ├── service/                  # 业务逻辑层
│   │   ├── mapper/                   # 数据访问层
│   │   ├── entity/                   # 实体类
│   │   ├── config/                   # 配置类
│   │   └── security/                 # 安全认证
│   ├── src/main/resources/
│   │   ├── application.yml           # 应用配置
│   │   └── db/schema.sql             # 数据库脚本
│   └── pom.xml                       # Maven 配置
│
├── frontend/                         # 前端项目
│   ├── src/
│   │   ├── views/                    # 页面组件
│   │   ├── layouts/                  # 布局组件
│   │   ├── stores/                   # Pinia 状态管理
│   │   ├── router/                   # 路由配置
│   │   └── utils/                    # 工具函数
│   ├── vite.config.js                # Vite 配置
│   └── package.json                  # npm 配置
│
└── DEPLOYMENT.md                     # 本部署文档
```

---

## 九、技术支持

如遇到其他问题，请检查：
1. 各软件版本是否符合要求
2. 配置文件是否正确修改
3. 数据库表结构是否完整
4. 网络端口是否正常开放
