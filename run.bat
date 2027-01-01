@echo off
setlocal EnableExtensions DisableDelayedExpansion
pushd "%~dp0" || exit /b 1
title SIS Phone - USB install
set "APP=com.scalablesis.dialer"
set "MODE=smooth"
if /I "%~1"=="debug" set "MODE=debug"
if /I "%~1"=="apk" set "MODE=apk"
if /I "%~1"=="test" set "MODE=test"
if /I "%~1"=="logs" set "MODE=logs"
set "SDK="
if exist "%ANDROID_HOME%\platform-tools\adb.exe" set "SDK=%ANDROID_HOME%"
if not defined SDK if exist "%ANDROID_SDK_ROOT%\platform-tools\adb.exe" set "SDK=%ANDROID_SDK_ROOT%"
if not defined SDK if exist "%USERPROFILE%\.local\android-sdk\platform-tools\adb.exe" set "SDK=%USERPROFILE%\.local\android-sdk"
if not defined SDK if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" set "SDK=%LOCALAPPDATA%\Android\Sdk"
if not defined SDK if exist "local.properties" for /f "tokens=1,* delims==" %%G in ('findstr /b "sdk.dir=" "local.properties"') do set "SDK=%%H"
if defined SDK set "SDK=%SDK:\:=:%"
if defined SDK set "SDK=%SDK:\\=\%"
if defined SDK set "ANDROID_HOME=%SDK%"
if defined SDK set "ANDROID_SDK_ROOT=%SDK%"
set "ADB="
if defined SDK if exist "%SDK%\platform-tools\adb.exe" set "ADB=%SDK%\platform-tools\adb.exe"
if not defined ADB for /f "delims=" %%A in ('where adb.exe 2^>nul') do if not defined ADB set "ADB=%%A"
if /I "%MODE%"=="test" goto build
if not defined ADB goto noAdb

echo [1/3] Looking for exactly one authorised USB phone...
"%ADB%" start-server >nul
"%ADB%" -d get-state 2>nul | findstr /x "device" >nul
if errorlevel 1 goto noDevice
if /I "%MODE%"=="logs" goto logs
if /I "%MODE%"=="apk" goto prebuilt
:build
if not exist "%JAVA_HOME%\bin\javac.exe" if exist "%ProgramFiles%\Android\Android Studio\jbr\bin\javac.exe" set "JAVA_HOME=%ProgramFiles%\Android\Android Studio\jbr"
if not exist "%JAVA_HOME%\bin\javac.exe" if exist "%LOCALAPPDATA%\Programs\Android Studio\jbr\bin\javac.exe" set "JAVA_HOME=%LOCALAPPDATA%\Programs\Android Studio\jbr"
if not exist "%JAVA_HOME%\bin\java.exe" set "JAVA_HOME="
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
where java.exe >nul 2>&1
if errorlevel 1 goto noJava
if /I "%MODE%"=="test" goto tests
set "TASK=assembleSmooth"
if /I "%MODE%"=="debug" set "TASK=assembleDebug"
echo [2/3] Building %MODE% with your own debug signing key...
call "%~dp0gradlew.bat" :app:%TASK% --console=plain
if errorlevel 1 goto buildError
set "APK=%~dp0app\build\outputs\apk\%MODE%\app-%MODE%.apk"
goto install
:prebuilt
call "%~dp0apk\assemble.bat"
if errorlevel 1 goto buildError
echo [2/3] Using the included APK. This has a separate test signing key.
set "APK=%~dp0apk\SIS-Phone.apk"
:install
if not exist "%APK%" goto buildError
echo [3/3] Installing "%APK%"
"%ADB%" -d install -r -t "%APK%"
if errorlevel 1 goto installError
"%ADB%" -d shell am start -n "%APP%/.MainActivity"
if errorlevel 1 goto launchError
echo Done. Choose Phone as your default dialer when prompted.
echo To test the audio open Settings, Sound and vibration, Preview laughter.
goto ok
:logs
echo Showing local ringback events. Press Ctrl+C to exit.
"%ADB%" -d logcat -s SisRingback:D
goto ok
:tests
call "%~dp0gradlew.bat" :app:testDebugUnitTest --console=plain
if errorlevel 1 goto buildError
goto ok
:noAdb
echo Android platform-tools not found. Install them or set ANDROID_HOME to your SDK folder.
goto fail
:noDevice
"%ADB%" devices -l
echo Connect one Android phone by USB. Unlock it, enable USB debugging and accept the PC prompt.
goto fail
:noJava
echo Install JDK 17 or 21 or use the Android Studio bundled JDK. For a fresh install use run.bat apk.
goto fail
:buildError
echo Build or test failed. Check the first error above and the Android SDK 36 installation.
echo No older build was installed.
goto fail
:installError
echo Installation failed. If signatures differ, run the source build with the original debug keystore.
echo APK mode and local builds use different signing keys. No uninstall or data reset was attempted.
goto fail
:launchError
echo Installed, but automatic launch failed. Open Phone from the app drawer.
goto fail
:fail
if not defined SIS_NO_PAUSE pause
popd
exit /b 1
:ok
if not defined SIS_NO_PAUSE pause
popd
exit /b 0
