@echo off
setlocal
cd /d "%~dp0GUICalculator"
where javac >nul 2>nul || (echo JDK 17 or newer is required. & exit /b 1)
if not exist build\classes mkdir build\classes
javac --release 17 -encoding UTF-8 -d build\classes src\main\java\*.java src\test\java\*.java
if errorlevel 1 exit /b 1
java -cp build\classes CalculatorEngineTest
if errorlevel 1 exit /b 1
java -cp build\classes ScientificEngineTest
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -cp build\classes CalculatorUiTest
if errorlevel 1 exit /b 1
if not exist build\app mkdir build\app
javac --release 17 -encoding UTF-8 -d build\app src\main\java\*.java
if errorlevel 1 exit /b 1
jar --create --file ..\Forma.jar --main-class Calculator -C build\app .
if errorlevel 1 exit /b 1
echo Built Forma.jar



