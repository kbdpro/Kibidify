@echo off
title Kibidify APK Derleme Araci
color 0A
echo ===================================================
echo               KIBIDIFY APK DERLEYICI
echo ===================================================
echo.

where java >nul 2>nul
if %errorlevel% neq 0 (
    echo [HATA] Java bulunamadi. Lutfen Java JDK 17 veya uzeri yukleyin.
    pause
    exit /b 1
)

echo Java bulundu.
echo.

if not exist "%ANDROID_HOME%" (
    if not exist "%LOCALAPPDATA%\Android\Sdk" (
        echo [BILGI] Android SDK yuklu degil veya ANDROID_HOME tanimli degil.
        echo Kibidify projesini Android Studio ile acabilir veya
        echo GitHub Actions ile tek tikla APK ciktisi alabilirsiniz.
        echo.
    )
)

echo Gradle Release APK derlemesi baslatiliyor...
echo.
call gradlew.bat assembleRelease

if %errorlevel% equ 0 (
    echo.
    echo ===================================================
    echo [BASARILI] Kibidify APK basariyla olusturuldu!
    echo Konum: app\build\outputs\apk\release\app-release.apk
    echo ===================================================
) else (
    echo.
    echo [BILGI] Yerel ortamda derleme tamamlanamadiysa projeyi
    echo Android Studio ile acip "Build > Build APK" yapabilirsin.
)
pause
