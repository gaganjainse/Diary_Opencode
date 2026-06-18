@if "%DEBUG%"=="" @echo off
@rem Set local scope
setlocal enabledelayedexpansion

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.

set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

set DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"
set GRADLE_HOME=%TEMP%\gradle-8.2

if exist "%GRADLE_HOME%\bin\gradle.bat" (
    set "GRADLE_CMD=%GRADLE_HOME%\bin\gradle.bat"
) else (
    echo Gradle not found at %GRADLE_HOME%
    exit /b 1
)

"%GRADLE_CMD%" %*
