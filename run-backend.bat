@echo off
setlocal

set "BACKEND_DIR=%~dp0backend"
set "JAR_PATH=%BACKEND_DIR%\target\backend-0.0.1-SNAPSHOT-exec.jar"
set "SPRING_PROFILE=demo"
set "ENV_FILE=%~dp0.env"

if not exist "%BACKEND_DIR%" (
    echo Backend directory not found:
    echo %BACKEND_DIR%
    pause
    exit /b 1
)

echo Starting backend...
echo.
echo Check these if startup fails:
echo 1. backend\src\main\resources\application-demo.yml
echo 2. MySQL username and password
echo 3. Redis host, port, and password
echo 4. MySQL and Redis are running
echo.
echo Spring profile: %SPRING_PROFILE%
echo API: http://127.0.0.1:8082
echo Swagger: http://127.0.0.1:8082/swagger-ui.html
echo.

if exist "%ENV_FILE%" (
    echo Loading local environment from .env...
    for /f "usebackq tokens=1,* delims==" %%A in ("%ENV_FILE%") do (
        if not "%%A"=="" if not "%%A:~0,1%%"=="#" set "%%A=%%B"
    )
    echo.
)

if exist "%JAR_PATH%" (
    echo Found built JAR. Starting with java -jar...
    java -jar "%JAR_PATH%" --spring.profiles.active=%SPRING_PROFILE%
    goto :end
)

where mvn >nul 2>nul
if errorlevel 1 (
    echo Maven was not found and the JAR does not exist:
    echo %JAR_PATH%
    echo.
    echo Install Maven or run these commands manually:
    echo cd /d "%BACKEND_DIR%"
    echo mvn clean package
    pause
    exit /b 1
)

echo Built JAR not found. Starting with Maven...
pushd "%BACKEND_DIR%"
mvn spring-boot:run "-Dspring-boot.run.profiles=%SPRING_PROFILE%"
set "EXIT_CODE=%ERRORLEVEL%"
popd
exit /b %EXIT_CODE%

:end
endlocal
