@echo off
chcp 65001 >nul
echo ========================================
echo   漂浮岛农场物语 - 运行脚本
echo ========================================
echo.

set "BUILD_DIR=build\classes"

if not exist "%BUILD_DIR%" (
    echo [错误] 未找到编译文件！
    echo 请先执行 compile.bat 编译项目。
    echo.
    pause
    exit /b 1
)

echo [信息] 正在启动游戏...
echo.

cd /d "%~dp0"
java -cp "%BUILD_DIR%" com.floatingisland.Main

if %ERRORLEVEL% neq 0 (
    echo.
    echo [错误] 游戏运行时发生错误！
    pause
    exit /b 1
)

echo.
echo [信息] 游戏已退出。
echo.
