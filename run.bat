@echo off
setlocal
cd /d "%~dp0"

rem Use an existing JAVA_HOME or find a standard Eclipse Temurin installation.
if not defined JAVA_HOME (
    for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\jdk-*-hotspot") do set "JAVA_HOME=%%~fD"
)
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

where javac >nul 2>nul
if errorlevel 1 (
    echo Java JDK was not found. Install a JDK and restart VS Code, then try again.
    pause
    exit /b 1
)

if not exist out mkdir out
javac -d out src\studentmanagement\Student.java src\studentmanagement\StudentManagement.java
if errorlevel 1 (
    echo Compilation failed. Please check the error messages above.
    pause
    exit /b 1
)

java -cp out studentmanagement.StudentManagement
