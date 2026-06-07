@echo off
setlocal enabledelayedexpansion
title Maps HUD - Gerar APK

REM ============================================================
REM  Gera o APK do Maps HUD.
REM  Na primeira vez baixa o Java (JDK), o Android SDK e o
REM  Gradle dentro da pasta .buildtools (uns 700 MB no total).
REM  Depois disso e rapido. Precisa de internet so na 1a vez.
REM ============================================================

set "ROOT=%~dp0"
set "TOOLS=%ROOT%.buildtools"
if not exist "%TOOLS%" mkdir "%TOOLS%"

echo.
echo ===============================================
echo   Maps HUD - gerando o APK
echo ===============================================
echo.

REM ---------- 1) JDK 17 (Temurin) ----------
set "JDK_DIR=%TOOLS%\jdk"
if not exist "%JDK_DIR%\bin\java.exe" (
    echo [1/4] Baixando o Java JDK 17 ...
    powershell -NoProfile -Command "try { Invoke-WebRequest -Uri 'https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse' -OutFile '%TOOLS%\jdk.zip' } catch { exit 1 }"
    if errorlevel 1 goto :erro_download
    echo       Extraindo o Java ...
    powershell -NoProfile -Command "Expand-Archive -Force '%TOOLS%\jdk.zip' '%TOOLS%\jdk_tmp'"
    for /d %%D in ("%TOOLS%\jdk_tmp\*") do move "%%D" "%JDK_DIR%" >nul
    rmdir /s /q "%TOOLS%\jdk_tmp"
    del "%TOOLS%\jdk.zip"
) else (
    echo [1/4] Java JDK ja instalado.
)
set "JAVA_HOME=%JDK_DIR%"
set "PATH=%JAVA_HOME%\bin;%PATH%"

REM ---------- 2) Android command-line tools ----------
set "SDK=%TOOLS%\android-sdk"
set "CLT=%SDK%\cmdline-tools\latest"
if not exist "%CLT%\bin\sdkmanager.bat" (
    echo [2/4] Baixando o Android SDK ...
    powershell -NoProfile -Command "try { Invoke-WebRequest -Uri 'https://dl.google.com/android/repository/commandlinetools-win-11076708_latest.zip' -OutFile '%TOOLS%\clt.zip' } catch { exit 1 }"
    if errorlevel 1 goto :erro_download
    powershell -NoProfile -Command "Expand-Archive -Force '%TOOLS%\clt.zip' '%TOOLS%\clt_tmp'"
    if not exist "%SDK%\cmdline-tools" mkdir "%SDK%\cmdline-tools"
    move "%TOOLS%\clt_tmp\cmdline-tools" "%CLT%" >nul
    rmdir /s /q "%TOOLS%\clt_tmp"
    del "%TOOLS%\clt.zip"
) else (
    echo [2/4] Android SDK ja presente.
)
set "ANDROID_HOME=%SDK%"
set "ANDROID_SDK_ROOT=%SDK%"

echo       Aceitando as licencas do Android ...
set "LIC=%SDK%\licenses"
if not exist "%LIC%" mkdir "%LIC%"
> "%LIC%\android-sdk-license" echo.
>> "%LIC%\android-sdk-license" echo 8933bad161af4178b1185d1a37fbf41ea5269c55
>> "%LIC%\android-sdk-license" echo d56f5187479451eabf01fb78af6dfcb131a6481e
>> "%LIC%\android-sdk-license" echo 24333f8a63b6825ea9c5514f83c2829b004d1fee
> "%LIC%\android-sdk-preview-license" echo.
>> "%LIC%\android-sdk-preview-license" echo 84831b9409646a918e30573bab4c9c91346d8abd
echo       Instalando componentes do Android ...
call "%CLT%\bin\sdkmanager.bat" --sdk_root="%SDK%" "platform-tools" "platforms;android-34" "build-tools;34.0.0"

REM ---------- 3) Gradle 8.7 ----------
set "GRADLE_DIR=%TOOLS%\gradle-8.7"
if not exist "%GRADLE_DIR%\bin\gradle.bat" (
    echo [3/4] Baixando o Gradle ...
    powershell -NoProfile -Command "try { Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-8.7-bin.zip' -OutFile '%TOOLS%\gradle.zip' } catch { exit 1 }"
    if errorlevel 1 goto :erro_download
    powershell -NoProfile -Command "Expand-Archive -Force '%TOOLS%\gradle.zip' '%TOOLS%'"
    del "%TOOLS%\gradle.zip"
) else (
    echo [3/4] Gradle ja instalado.
)

REM ---------- local.properties ----------
set "SDKP=%SDK:\=/%"
> "%ROOT%local.properties" echo sdk.dir=%SDKP%

REM ---------- 4) Compilar o APK ----------
REM Remove a barra final do caminho (senao ela escapa as aspas no Windows).
set "PROJ=%ROOT%"
if "%PROJ:~-1%"=="\" set "PROJ=%PROJ:~0,-1%"
echo [4/4] Compilando o APK (pode demorar na 1a vez) ...
call "%GRADLE_DIR%\bin\gradle.bat" -p "%PROJ%" assembleDebug
if errorlevel 1 goto :erro_build

set "APK=%ROOT%app\build\outputs\apk\debug\app-debug.apk"
if not exist "%APK%" goto :erro_build
copy /Y "%APK%" "%ROOT%MapsHUD.apk" >nul

echo.
echo ===============================================
echo   PRONTO! APK gerado:
echo   %ROOT%MapsHUD.apk
echo.
echo   Copie esse arquivo para o celular e instale.
echo ===============================================
echo.
pause
exit /b 0

:erro_download
echo.
echo  ERRO ao baixar uma ferramenta. Verifique sua conexao com a internet
echo  e rode o build.bat novamente.
echo.
pause
exit /b 1

:erro_build
echo.
echo  ERRO ao compilar o APK. Veja as mensagens acima.
echo.
pause
exit /b 1
