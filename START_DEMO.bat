@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>&1
if errorlevel 1 (
    echo Install JDK 21 and reopen this launcher.
    pause
    exit /b 1
)
echo WorkHub Case Study Demo
echo [1] MySQL demo
echo [2] Offline practice
echo [Q] Quit
choice /c 12Q /n /m "Choose 1, 2, or Q: "
if errorlevel 3 exit /b 0
if errorlevel 2 (
    java -jar workhub.jar --memory
) else (
    java -jar workhub.jar
)
pause
