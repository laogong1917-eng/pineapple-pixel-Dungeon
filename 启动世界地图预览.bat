@echo off
chcp 65001 >nul
cd /d "%~dp0"
java -Dfile.encoding=UTF-8 -cp "desktop\build\libs\desktop-4.0.3.jar" com.shatteredpixel.shatteredpixeldungeon.desktop.WorldPreview
if errorlevel 1 pause
