@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ============================================================
echo     私家车位预约管理系统 - 环境检测工具 (Windows)
echo ============================================================
echo.

set "PASS=0"
set "FAIL=0"
set "MISSING="

:: 检测 Java
echo [1/4] 检测 Java 环境...
where java >nul 2>&1
if %errorlevel% equ 0 (
    for /f "tokens=3" %%i in ('java -version 2^>^&1 ^| findstr /i "version"') do (
        set "JAVA_VER=%%i"
        set "JAVA_VER=!JAVA_VER:"=!"
    )
    echo       √ Java 已安装: !JAVA_VER!
    set /a PASS+=1
) else (
    echo       × Java 未安装
    set /a FAIL+=1
    set "MISSING=!MISSING!Java "
)
echo.

:: 检测 Maven
echo [2/4] 检测 Maven 环境...
where mvn >nul 2>&1
if %errorlevel% equ 0 (
    for /f "tokens=3" %%i in ('mvn -version 2^>^&1 ^| findstr /i "Apache Maven"') do (
        set "MVN_VER=%%i"
    )
    echo       √ Maven 已安装: !MVN_VER!
    set /a PASS+=1
) else (
    echo       × Maven 未安装
    set /a FAIL+=1
    set "MISSING=!MISSING!Maven "
)
echo.

:: 检测 Node.js
echo [3/4] 检测 Node.js 环境...
where node >nul 2>&1
if %errorlevel% equ 0 (
    for /f "tokens=*" %%i in ('node -v') do set "NODE_VER=%%i"
    echo       √ Node.js 已安装: !NODE_VER!
    set /a PASS+=1
    
    :: 检测 npm
    where npm >nul 2>&1
    if !errorlevel! equ 0 (
        for /f "tokens=*" %%i in ('npm -v') do set "NPM_VER=%%i"
        echo       √ npm 已安装: !NPM_VER!
    )
) else (
    echo       × Node.js 未安装
    set /a FAIL+=1
    set "MISSING=!MISSING!Node.js "
)
echo.

:: 检测 MySQL
echo [4/4] 检测 MySQL 环境...
where mysql >nul 2>&1
if %errorlevel% equ 0 (
    for /f "tokens=3" %%i in ('mysql --version 2^>^&1') do (
        set "MYSQL_VER=%%i"
    )
    echo       √ MySQL 已安装: !MYSQL_VER!
    set /a PASS+=1
) else (
    echo       × MySQL 未安装或未添加到 PATH
    set /a FAIL+=1
    set "MISSING=!MISSING!MySQL "
)
echo.

:: 输出结果
echo ============================================================
echo                        检测结果
echo ============================================================
echo.
echo   通过: %PASS%/4    失败: %FAIL%/4
echo.

if %FAIL% equ 0 (
    echo   ★ 恭喜！您的环境满足运行要求 ★
    echo.
    echo   可以执行以下命令启动项目:
    echo   ----------------------------------------
    echo   1. 初始化数据库:
    echo      mysql -u root -p parking_reservation ^< backend/src/main/resources/db/schema.sql
    echo.
    echo   2. 启动后端:
    echo      cd backend ^&^& mvn spring-boot:run
    echo.
    echo   3. 启动前端:
    echo      cd frontend ^&^& npm install ^&^& npm run dev
    echo   ----------------------------------------
) else (
    echo   ✗ 缺少以下环境: %MISSING%
    echo.
    echo   请按以下指引安装缺失的软件:
    echo   ============================================================
    
    echo %MISSING% | findstr /i "Java" >nul
    if !errorlevel! equ 0 (
        echo.
        echo   【Java 安装指南】
        echo   下载地址: https://www.oracle.com/java/technologies/downloads/#java8
        echo   或使用 OpenJDK: https://adoptium.net/
        echo   安装后需配置 JAVA_HOME 环境变量
    )
    
    echo %MISSING% | findstr /i "Maven" >nul
    if !errorlevel! equ 0 (
        echo.
        echo   【Maven 安装指南】
        echo   下载地址: https://maven.apache.org/download.cgi
        echo   解压后将 bin 目录添加到 PATH 环境变量
        echo   配置阿里云镜像加速: 编辑 ~/.m2/settings.xml
    )
    
    echo %MISSING% | findstr /i "Node" >nul
    if !errorlevel! equ 0 (
        echo.
        echo   【Node.js 安装指南】
        echo   下载地址: https://nodejs.org/ (推荐 LTS 版本)
        echo   安装后 npm 会自动安装
        echo   配置淘宝镜像: npm config set registry https://registry.npmmirror.com
    )
    
    echo %MISSING% | findstr /i "MySQL" >nul
    if !errorlevel! equ 0 (
        echo.
        echo   【MySQL 安装指南】
        echo   下载地址: https://dev.mysql.com/downloads/mysql/
        echo   安装时记住设置的 root 密码
        echo   将 MySQL bin 目录添加到 PATH 环境变量
    )
    echo.
    echo   ============================================================
)

echo.
pause
