@echo off
title Gym Management System

cd /d "%~dp0"

if not exist out mkdir out

dir /s /b src\*.java > sources.txt

javac -d out @sources.txt

del sources.txt

if errorlevel 1 (
    echo.
    echo Compilation failed!
    pause
    exit /b 1
)

java -cp out gym.Main

pause
