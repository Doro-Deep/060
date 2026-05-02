@echo off
chcp 65001 >nul
echo ========================================
echo   漂浮岛农场物语 - 构建可执行JAR
echo ========================================
echo.

set "BUILD_DIR=build\classes"
set "JAR_NAME=FloatingIslandFarm.jar"

if not exist "%BUILD_DIR%" (
    echo [错误] 未找到编译文件！
    echo 请先执行 compile.bat 编译项目。
    echo.
    pause
    exit /b 1
)

echo [1/2] 创建 MANIFEST.MF 文件...
echo Main-Class: com.floatingisland.Main > manifest.tmp
echo.

echo [2/2] 构建 JAR 文件...
cd /d "%~dp0"
jar cvfm "%JAR_NAME%" manifest.tmp -C "%BUILD_DIR%" .

del manifest.tmp

if exist "%JAR_NAME%" (
    echo.
    echo ========================================
    echo   构建成功！
    echo   生成文件: %JAR_NAME%
    echo ========================================
    echo.
    echo 运行方式:
    echo   1. 双击 %JAR_NAME% 直接运行
    echo   2. 或执行: java -jar %JAR_NAME%
    echo.
    pause
) else (
    echo.
    echo [错误] JAR 构建失败！
    pause
    exit /b 1
)
