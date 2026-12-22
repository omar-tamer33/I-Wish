@echo off
setlocal
set "APP_HOME=%~dp0"
java --module-path "%APP_HOME%lib" -m com.iwish.client/com.iwish.client.App %*
if errorlevel 1 pause
