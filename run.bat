@echo off
title TaskBoard Manager
echo Iniciando TaskBoard Manager...
java -cp "lib\mysql-connector-j-8.0.33.jar;bin" main.Main
if %errorlevel% neq 0 (
    echo.
    echo ❌ Erro ao executar a aplicacao
    echo Verifique se o projeto foi compilado corretamente
    pause
)
