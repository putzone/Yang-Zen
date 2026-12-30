@echo off
rem Compila e corre o Yang Zen no PC (Windows). Precisa de Java 17+.
cd /d %~dp0
if not exist build\classes mkdir build\classes
dir /s /b core\src\main\java\*.java desktop\src\main\java\*.java > build\fontes.txt
javac -encoding UTF-8 -d build\classes @build\fontes.txt
java -cp build\classes com.putzone.yangzen.desktop.Main
