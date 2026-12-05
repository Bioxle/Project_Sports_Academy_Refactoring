@echo off
setlocal

cd /d "%~dp0"

"runtime\bin\java.exe" ^
    --module-path "app.jar;lib" ^
    --module com.example.SprotsAcademy/com.example.SprotsAcademy.ui.App

set "EXIT_CODE=%ERRORLEVEL%"

if not "%EXIT_CODE%"=="0" (
    echo.
    echo Application failed to start.
    pause
)

endlocal & exit /b %EXIT_CODE%