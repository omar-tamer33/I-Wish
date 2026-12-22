@echo off
setlocal EnableExtensions

REM ============================================================
REM i-Wish executable package builder
REM Run this file from anywhere. It must be in the i-Wish root,
REM beside the Client, Server, and Shared folders.
REM Does NOT edit source files, POM files, or module-info.java.
REM Requires JDK 21 and Maven 3.8+ (or compatible).
REM ============================================================

set "ROOT=%~dp0"
set "DIST=%ROOT%Delivery-Executables"

REM Use the JDK bundled with Apache NetBeans (not a JRE).
set "JAVA_HOME=C:\Program Files\Apache NetBeans\jdk"
if not exist "%JAVA_HOME%\bin\javac.exe" (
    echo ERROR: JDK compiler not found:
    echo %JAVA_HOME%\bin\javac.exe
    echo Check the JDK path configured in your NetBeans installation.
    goto :failed
)
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo.
echo ============================================
echo       i-Wish - Build Executable Packages
echo ============================================
echo.

where java >nul 2>nul
if errorlevel 1 (
    echo ERROR: Java was not found in the configured JDK.
    goto :failed
)

echo Using JDK:
echo %JAVA_HOME%
java -version

set "MVN=C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd"
if not exist "%MVN%" (
    echo ERROR: NetBeans Maven was not found at:
    echo %MVN%
    echo Please check the Maven installation path.
    goto :failed
)

for %%D in ("Client" "Server" "Shared") do (
    if not exist "%ROOT%%%~D\pom.xml" (
        echo ERROR: Missing %%~D\pom.xml
        echo Put this script in the i-Wish root folder.
        goto :failed
    )
)

echo [1/7] Installing Shared into the local Maven repository...
call "%MVN%" -f "%ROOT%Shared\pom.xml" clean install
if errorlevel 1 goto :failed

echo.
echo [2/7] Building Client...
call "%MVN%" -f "%ROOT%Client\pom.xml" clean package
if errorlevel 1 goto :failed

echo.
echo [3/7] Building Server...
call "%MVN%" -f "%ROOT%Server\pom.xml" clean package
if errorlevel 1 goto :failed

echo.
echo [4/7] Creating output folders...
if not exist "%DIST%\Client\lib" mkdir "%DIST%\Client\lib"
if not exist "%DIST%\Server\lib" mkdir "%DIST%\Server\lib"

echo.
echo [5/7] Copying Client runtime dependencies...
call "%MVN%" -f "%ROOT%Client\pom.xml" org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy-dependencies -DincludeScope=runtime "-DoutputDirectory=%DIST%\Client\lib"
if errorlevel 1 goto :failed

echo.
echo [6/7] Copying Server runtime dependencies...
call "%MVN%" -f "%ROOT%Server\pom.xml" org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy-dependencies -DincludeScope=runtime "-DoutputDirectory=%DIST%\Server\lib"
if errorlevel 1 goto :failed

echo.
echo [7/7] Copying application JARs and creating launchers...
copy /Y "%ROOT%Client\target\Client-1.0-SNAPSHOT.jar" "%DIST%\Client\lib\Client-1.0-SNAPSHOT.jar" >nul
if errorlevel 1 goto :failed

copy /Y "%ROOT%Server\target\Server-1.0-SNAPSHOT.jar" "%DIST%\Server\lib\Server-1.0-SNAPSHOT.jar" >nul
if errorlevel 1 goto :failed

(
echo @echo off
echo setlocal
echo set "APP_HOME=%%~dp0"
echo java --module-path "%%APP_HOME%%lib" -m com.iwish.client/com.iwish.client.App %%*
echo if errorlevel 1 pause
) > "%DIST%\Client\Run-Client.bat"

(
echo @echo off
echo setlocal
echo set "APP_HOME=%%~dp0"
echo java --module-path "%%APP_HOME%%lib" -m com.iwish.server/com.iwish.server.App %%*
echo if errorlevel 1 pause
) > "%DIST%\Server\Run-Server.bat"

(
echo i-Wish executable package
echo.
echo Requirements:
echo - JDK 21 installed and java available in PATH.
echo - Apache Derby Network Server/database running at localhost:1527.
echo - Database name and credentials must match the application configuration.
echo.
echo Run the server first:
echo   Server\Run-Server.bat
echo.
echo Then run the client:
echo   Client\Run-Client.bat
echo.
echo Each application folder contains its application JAR and runtime libraries.
echo Shared is included as a dependency in each lib folder.
echo.
echo This package is built from the existing Maven projects without modifying
echo source code, pom.xml files, or module-info.java.
) > "%DIST%\README-RUN.txt"

echo.
echo ============================================
echo BUILD COMPLETED
echo ============================================
echo Output:
echo %DIST%
echo.
echo Start the server with:
echo   Delivery-Executables\Server\Run-Server.bat
echo.
echo Then start the client with:
echo   Delivery-Executables\Client\Run-Client.bat
echo.
echo IMPORTANT:
echo - Run on a machine with JDK 21 available in PATH.
echo - Derby must be running at localhost:1527.
echo - Test on the submission computer before delivery.
echo.
pause
exit /b 0

:failed
echo.
echo BUILD FAILED. Read the error above.
echo No source code or project configuration files were changed.
pause
exit /b 1
