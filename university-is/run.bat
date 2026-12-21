@echo off
cd /d "%~dp0"
javac -encoding UTF-8 -d out src\university\*.java test\university\*.java || exit /b 1
if "%1"=="test" (java -cp out university.UniversityTest) else (java -cp out university.ConsoleApp)
