@echo off
chcp 65001 >nul
echo Compilando o projeto...

if not exist out mkdir out

javac -encoding UTF-8 -d out src\drone\*.java

if %ERRORLEVEL% NEQ 0 (
    echo ERRO: Falha na compilacao!
    pause
    exit /b 1
)

echo Compilacao bem-sucedida!
echo.
echo Iniciando simulacao...
echo.
java -cp out drone.SimulacaoDrone
pause

