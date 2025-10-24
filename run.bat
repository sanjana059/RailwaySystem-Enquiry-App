@echo off
echo Compiling...
javac -d . com\railway\app\RailwayApp.java
if errorlevel 1 (
  echo Compilation failed.
  pause
  exit /b 1
)
echo Running...
java com.railway.app.RailwayApp
pause
