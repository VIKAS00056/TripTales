@echo off
title TripTales Spring Boot Backend Server
color 0A

echo ===================================================
echo       TripTales Spring Boot Backend Server
echo ===================================================
echo.

cd /d "%~dp0backend"

set DB_PASSWORD=2004
set MYSQLPASSWORD=2004
set DB_USERNAME=root

echo [1/3] Checking MySQL configuration...
echo Database User: root
echo Database Password: **** (2004)
echo.

echo [2/3] Setting up Device Connection...
where adb >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo [*] Checking connected Android devices for USB Port Forwarding...
    adb reverse tcp:8080 tcp:8080 >nul 2>&1
    if %ERRORLEVEL% EQU 0 (
        echo [OK] USB Port Forwarding is ACTIVE!
        echo      Mobile can connect via USB at: http://127.0.0.1:8080/api/
    ) else (
        echo [i] No USB device detected. If using USB, enable USB Debugging.
    )
) else (
    echo [i] adb not found in PATH.
)
echo.

echo [3/3] Detected Local Wi-Fi IPv4 Address:
for /f "tokens=*" %%i in ('powershell -NoProfile -Command "Get-NetIPAddress -AddressFamily IPv4 -InterfaceAlias 'Wi-Fi*' -ErrorAction SilentlyContinue | Select-Object -ExpandProperty IPAddress"') do set WIFI_IP=%%i

if defined WIFI_IP (
    echo [OK] Your current Wi-Fi IP is: %WIFI_IP%
    echo      Wi-Fi Backend API URL: http://%WIFI_IP%:8080/api/
) else (
    ipconfig | findstr /i "IPv4"
)
echo.
echo ===================================================
echo  CONNECTION GUIDE FOR MOBILE:
echo  1. USB MODE (Recommended and Fastest):
echo     Keep phone plugged via USB. The app will auto-
echo     connect to http://127.0.0.1:8080/api/
echo.
echo  2. WI-FI MODE:
echo     Make sure Mobile and PC are on the same Wi-Fi.
echo     In Windows Settings -^> Network -^> Wi-Fi:
echo     Set network profile to 'Private Network'.
echo ===================================================
echo.

echo Starting Spring Boot Server on port 8080...
echo (Press Ctrl+C to stop the server)
echo.

call .\mvnw.cmd spring-boot:run

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Spring Boot failed to start.
    pause
)
