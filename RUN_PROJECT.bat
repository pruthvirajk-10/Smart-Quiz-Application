@echo off
if not exist out mkdir out
echo Compiling Smart Quiz Application...
javac -encoding UTF-8 -d out src\SmartQuizApplication.java
if errorlevel 1 (
  echo Compilation failed. Check JDK installation and PATH.
  pause
  exit /b 1
)
java -cp out SmartQuizApplication
pause
