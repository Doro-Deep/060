@echo off
chcp 65001 >nul
echo ========================================
echo   漂浮岛农场物语 - 编译脚本
echo ========================================
echo.

set "SRC_DIR=src\main\java"
set "BUILD_DIR=build\classes"
set "LIB_DIR=lib"

if not exist "%BUILD_DIR%" mkdir "%BUILD_DIR%"

echo [1/2] 正在编译 Java 源代码...
echo.

set "JAVA_FILES="
for /r "%SRC_DIR%" %%f in (*.java) do (
    set "JAVA_FILES=%%JAVA_FILES%% "%%f""
)

javac -encoding UTF-8 -d "%BUILD_DIR%" -sourcepath "%SRC_DIR%" %JAVA_FILES%

if %ERRORLEVEL% neq 0 (
    echo.
    echo [错误] 编译失败！
    exit /b 1
)

echo.
echo [2/2] 编译成功！
echo.
echo ========================================
echo   编译完成！
echo   输出目录: %BUILD_DIR%
echo ========================================
echo.
echo 运行游戏请执行: run.bat
echo.
pause
