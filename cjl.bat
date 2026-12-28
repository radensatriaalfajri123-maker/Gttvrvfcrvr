@echo off
set "here=%cd%"
cd /d "%~dp0"
javac -encoding UTF-8 -d build-cli core\com\cjl\*.java && java -cp build-cli com.cjl.Shell "%here%" %*
