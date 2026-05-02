@echo off
chcp 65001 >nul
echo ========================================
echo   漂浮岛农场物语 - 调试运行模式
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

echo [信息] Java 版本:
java -version
echo.

echo [信息] 正在启动游戏（带调试信息）...
echo.
echo ========================================
echo   游戏输出（如果有错误会显示在这里）
echo ========================================
echo.

cd /d "%~dp0"
java -Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -cp "%BUILD_DIR%" com.floatingisland.Main

if %ERRORLEVEL% neq 0 (
    echo.
    echo ========================================
    echo   错误代码: %ERRORLEVEL%
    echo ========================================
    echo.
    pause
    exit /b 1
)

echo.
echo [信息] 游戏已正常退出。
echo.
