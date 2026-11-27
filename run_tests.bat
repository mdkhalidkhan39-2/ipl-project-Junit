@echo off
cd /d "%~dp0"
set J=lib\junit-platform-console-standalone.jar
if exist out rmdir /s /q out
mkdir out\main out\test
dir /s /b src\main\*.java > out\main.txt
dir /s /b src\test\*.java > out\test.txt
javac -d out\main @out\main.txt || exit /b 1
javac -cp out\main;%J% -d out\test @out\test.txt || exit /b 1
java -jar %J% execute -cp out\main;out\test --scan-classpath out\test --disable-banner
pause
