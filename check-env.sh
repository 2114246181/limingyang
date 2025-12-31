#!/bin/bash

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo "============================================================"
echo "    私家车位预约管理系统 - 环境检测工具 (Linux/Mac)"
echo "============================================================"
echo ""

PASS=0
FAIL=0
MISSING=""

# 检测 Java
echo "[1/4] 检测 Java 环境..."
if command -v java &> /dev/null; then
    JAVA_VER=$(java -version 2>&1 | head -n 1 | awk -F '"' '{print $2}')
    echo -e "      ${GREEN}√${NC} Java 已安装: $JAVA_VER"
    ((PASS++))
else
    echo -e "      ${RED}×${NC} Java 未安装"
    ((FAIL++))
    MISSING="$MISSING Java"
fi
echo ""

# 检测 Maven
echo "[2/4] 检测 Maven 环境..."
if command -v mvn &> /dev/null; then
    MVN_VER=$(mvn -version 2>&1 | head -n 1 | awk '{print $3}')
    echo -e "      ${GREEN}√${NC} Maven 已安装: $MVN_VER"
    ((PASS++))
else
    echo -e "      ${RED}×${NC} Maven 未安装"
    ((FAIL++))
    MISSING="$MISSING Maven"
fi
echo ""

# 检测 Node.js
echo "[3/4] 检测 Node.js 环境..."
if command -v node &> /dev/null; then
    NODE_VER=$(node -v)
    echo -e "      ${GREEN}√${NC} Node.js 已安装: $NODE_VER"
    ((PASS++))
    
    # 检测 npm
    if command -v npm &> /dev/null; then
        NPM_VER=$(npm -v)
        echo -e "      ${GREEN}√${NC} npm 已安装: $NPM_VER"
    fi
else
    echo -e "      ${RED}×${NC} Node.js 未安装"
    ((FAIL++))
    MISSING="$MISSING Node.js"
fi
echo ""

# 检测 MySQL
echo "[4/4] 检测 MySQL 环境..."
if command -v mysql &> /dev/null; then
    MYSQL_VER=$(mysql --version | awk '{print $3}')
    echo -e "      ${GREEN}√${NC} MySQL 已安装: $MYSQL_VER"
    ((PASS++))
else
    echo -e "      ${RED}×${NC} MySQL 未安装"
    ((FAIL++))
    MISSING="$MISSING MySQL"
fi
echo ""

# 输出结果
echo "============================================================"
echo "                       检测结果"
echo "============================================================"
echo ""
echo "  通过: $PASS/4    失败: $FAIL/4"
echo ""

if [ $FAIL -eq 0 ]; then
    echo -e "  ${GREEN}★ 恭喜！您的环境满足运行要求 ★${NC}"
    echo ""
    echo "  可以执行以下命令启动项目:"
    echo "  ----------------------------------------"
    echo "  1. 初始化数据库:"
    echo "     mysql -u root -p parking_reservation < backend/src/main/resources/db/schema.sql"
    echo ""
    echo "  2. 启动后端:"
    echo "     cd backend && mvn spring-boot:run"
    echo ""
    echo "  3. 启动前端:"
    echo "     cd frontend && npm install && npm run dev"
    echo "  ----------------------------------------"
else
    echo -e "  ${RED}✗ 缺少以下环境:${NC}$MISSING"
    echo ""
    echo "  请按以下指引安装缺失的软件:"
    echo "  ============================================================"
    
    if [[ $MISSING == *"Java"* ]]; then
        echo ""
        echo -e "  ${YELLOW}【Java 安装指南】${NC}"
        if [[ "$OSTYPE" == "darwin"* ]]; then
            echo "  Mac: brew install openjdk@8"
        else
            echo "  Ubuntu/Debian: sudo apt install openjdk-8-jdk"
            echo "  CentOS/RHEL: sudo yum install java-1.8.0-openjdk-devel"
        fi
        echo "  或下载: https://adoptium.net/"
    fi
    
    if [[ $MISSING == *"Maven"* ]]; then
        echo ""
        echo -e "  ${YELLOW}【Maven 安装指南】${NC}"
        if [[ "$OSTYPE" == "darwin"* ]]; then
            echo "  Mac: brew install maven"
        else
            echo "  Ubuntu/Debian: sudo apt install maven"
            echo "  CentOS/RHEL: sudo yum install maven"
        fi
        echo "  或下载: https://maven.apache.org/download.cgi"
    fi
    
    if [[ $MISSING == *"Node.js"* ]]; then
        echo ""
        echo -e "  ${YELLOW}【Node.js 安装指南】${NC}"
        if [[ "$OSTYPE" == "darwin"* ]]; then
            echo "  Mac: brew install node"
        else
            echo "  使用 nvm 安装 (推荐):"
            echo "    curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.39.0/install.sh | bash"
            echo "    nvm install 18"
        fi
        echo "  或下载: https://nodejs.org/"
        echo "  配置镜像: npm config set registry https://registry.npmmirror.com"
    fi
    
    if [[ $MISSING == *"MySQL"* ]]; then
        echo ""
        echo -e "  ${YELLOW}【MySQL 安装指南】${NC}"
        if [[ "$OSTYPE" == "darwin"* ]]; then
            echo "  Mac: brew install mysql && brew services start mysql"
        else
            echo "  Ubuntu/Debian: sudo apt install mysql-server"
            echo "  CentOS/RHEL: sudo yum install mysql-server"
        fi
        echo "  或下载: https://dev.mysql.com/downloads/mysql/"
    fi
    echo ""
    echo "  ============================================================"
fi

echo ""
