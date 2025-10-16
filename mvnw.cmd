@echo off
rem Minimal Maven wrapper launcher for Windows
rem It prefers .mvn\wrapper\maven-wrapper.jar but falls back to maven-wrapper.jar in repo root
setlocal
set "WRAPPER_DIR=%~dp0.mvn\wrapper"
set "WRAPPER_JAR=%WRAPPER_DIR%\maven-wrapper.jar"
if not exist "%WRAPPER_JAR%" (
  set "WRAPPER_JAR=%~dp0maven-wrapper.jar"
)
if not exist "%WRAPPER_JAR%" (
  echo ERROR: maven wrapper jar not found. Install Maven or add the wrapper jar to .mvn\wrapper\ or project root.
  exit /b 1
)
java -jar "%WRAPPER_JAR%" %*
