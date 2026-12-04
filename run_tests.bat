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
echo ============================================================
echo  CSC212 Phase 2 - automatic tests
echo ============================================================
if exist out rmdir /s /q out
if exist test-out rmdir /s /q test-out
echo Compiling...
"%JBIN%javac" -d out src\*.java || goto failed
"%JBIN%javac" -d test-out -cp out test\DemoTest.java test\SystemTest.java || goto failed
echo.
echo ---- Test 1: every menu option, typed automatically ----
"%JBIN%java" -cp "out;test-out" DemoTest
echo.
echo ---- Test 2: 20,000 random operations vs a reference ----
"%JBIN%java" -cp "out;test-out" SystemTest
echo.
pause
exit /b 0
:failed
echo.
echo  Compilation failed - see the messages above.
pause
exit /b 1
