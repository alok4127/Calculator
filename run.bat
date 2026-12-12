@echo off
cd /d "%~dp0"
if not exist Forma.jar (
  call build.bat
  if errorlevel 1 exit /b 1
)
java -jar Forma.jar
