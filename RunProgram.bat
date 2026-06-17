@echo off
title Kastur Contractors Ltd - Tender System
cd /d "%~dp0src"
echo Compiling...
javac -encoding UTF-8 Bidder.java Project.java KasturContractors.java
if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Compilation failed. Check the error messages above.
    pause
    exit /b
)
echo Compilation successful!
echo.
java KasturContractors
pause
