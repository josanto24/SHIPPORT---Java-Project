@echo off
title SHIPPORT - Server

cd /d "C:\26mcaa28\Ship-Port-Management - Copy"

echo.
echo ==========================================
echo          SHIPPORT - STARTING
echo ==========================================
echo.
echo Starting Spring Boot...
echo.

rem Reuse the current application when ready; never start a second instance on port 8080.
powershell -NoProfile -Command "$c=New-Object Net.Sockets.TcpClient; $occupied=$false; try{$c.Connect('localhost',8080);$occupied=$true}catch{}finally{$c.Close()}; if(-not $occupied){exit 1}; $r=[System.Net.HttpWebRequest]::Create('http://localhost:8080/api/reports/summary'); $r.AllowAutoRedirect=$false; try{$s=$r.GetResponse();$code=[int]$s.StatusCode;$s.Close()}catch [System.Net.WebException]{if($_.Exception.Response){$code=[int]$_.Exception.Response.StatusCode;$_.Exception.Response.Close()}else{exit 2}}; if($code -eq 200 -or $code -eq 401){exit 0}else{exit 2}" >nul 2>&1
if not errorlevel 1 goto READY
if errorlevel 2 goto PORT_CONFLICT

start "SHIPPORT Server" mvn "-Dmaven.repo.local=%CD%\.maven-repository" spring-boot:run

echo Waiting for SHIPPORT to start...

set /a ATTEMPTS=0

:CHECK
timeout /t 2 /nobreak >nul

powershell -NoProfile -Command "$r=[System.Net.HttpWebRequest]::Create('http://localhost:8080/api/reports/summary'); $r.AllowAutoRedirect=$false; try { $s=$r.GetResponse(); $code=[int]$s.StatusCode; $s.Close() } catch [System.Net.WebException] { if($_.Exception.Response){$code=[int]$_.Exception.Response.StatusCode; $_.Exception.Response.Close()}else{exit 1} }; if($code -eq 200 -or $code -eq 401){exit 0}else{exit 1}" >nul 2>&1

if not errorlevel 1 goto READY

set /a ATTEMPTS+=1
if %ATTEMPTS% GEQ 30 goto START_FAILED
goto CHECK

:PORT_CONFLICT
echo.
echo Port 8080 is occupied, but the SHIPPORT operational endpoint is not ready.
echo No second instance was started. Check the existing process before retrying.
pause
exit /b 1

:START_FAILED
echo.
echo SHIPPORT did not become ready on port 8080.
echo Check the server window for startup errors or another application using port 8080.
pause
exit /b 1

:READY
echo.
echo SHIPPORT is running!
echo Opening browser...
echo.

start "" "http://localhost:8080"

exit
