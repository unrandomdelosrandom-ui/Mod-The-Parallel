@echo off
where gradle >nul 2>nul
if errorlevel 1 (
  echo Necesitas Gradle 8.1.1 y JDK 17 instalados y en el PATH.
  pause
  exit /b 1
)
gradle build
echo El .jar esta en build\libs\
pause
