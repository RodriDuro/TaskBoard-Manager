@echo off
title TaskBoard Manager - Build Script
color 0A

echo.
echo ========================================
echo   TaskBoard Manager - Build Script
echo ========================================
echo.

echo [1/3] Limpando arquivos anteriores...
if exist bin rmdir /s /q bin
mkdir bin
echo ✅ Limpeza concluida

echo.
echo [2/3] Compilando projeto...
javac -cp "lib\mysql-connector-j-8.0.33.jar;." -d bin src\main\model\*.java src\main\dao\*.java src\main\service\*.java src\main\view\*.java src\main\util\*.java src\main\Main.java

if %errorlevel% equ 0 (
    echo ✅ Compilacao concluida com sucesso!
    echo.
    echo [3/3] Executando aplicacao...
    java -cp "lib\mysql-connector-j-8.0.33.jar;bin" main.Main
) else (
    echo ❌ Erro na compilacao!
    echo Verifique os erros acima e tente novamente.
    pause
)
