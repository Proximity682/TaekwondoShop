@echo off
cd /d "%~dp0"
set "PORT=%~1"
if not defined PORT set "PORT=61247"
if not exist build mkdir build
javac -encoding UTF-8 -cp "lib/*" -d build src/TaekwondoShop.java
if errorlevel 1 goto failed
java "-Djava.library.path=lib" "-Dsql.port=%PORT%" -cp "build;lib/*" TaekwondoShop
if errorlevel 1 goto failed
exit /b 0

:failed
echo.
echo The application could not start.
pause
exit /b 1
