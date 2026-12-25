@echo off
chcp 65001 >nul
cd /d "%~dp0"
java -Dfile.encoding=UTF-8 -Dspd.testmode=true -jar "desktop\build\libs\desktop-4.0.3.jar"
if errorlevel 1 pause
