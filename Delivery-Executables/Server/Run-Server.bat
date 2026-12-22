@echo off
setlocal
set "APP_HOME=%~dp0"
java --module-path "%APP_HOME%lib" -m com.iwish.server/com.iwish.server.App %*
if errorlevel 1 pause
