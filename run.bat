@echo off
echo Compiling AgriSync...
javac -d out -sourcepath src src\agrisync\Main.java
if errorlevel 1 goto end
echo Starting AgriSync (keep XAMPP MySQL running)...
java -cp "out;lib\mysql-connector-j-9.1.0.jar" agrisync.Main
:end
pause

//this file compiles and start the app
