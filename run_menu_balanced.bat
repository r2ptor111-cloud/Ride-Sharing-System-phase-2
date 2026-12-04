@echo off
setlocal
cd /d "%~dp0"
rem ---- find the Java compiler (on PATH, or in the usual install folders)
set "JBIN="
where javac >nul 2>nul && goto havejava
for /d %%D in ("%ProgramFiles%\Java\jdk*" "%ProgramFiles%\Eclipse Adoptium\jdk*" "%ProgramFiles%\Microsoft\jdk*") do if exist "%%~D\bin\javac.exe" set "JBIN=%%~D\bin\"
if defined JBIN goto havejava
echo.
echo  Java JDK was not found. Install a JDK (for example jdk-17) and run this file again.
echo.
pause
exit /b 1
:havejava
if exist out rmdir /s /q out
"%JBIN%javac" -d out src\*.java || (pause & exit /b 1)
cls
"%JBIN%java" -cp out Main balanced
echo.
pause
