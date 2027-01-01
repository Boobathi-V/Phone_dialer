@echo off
setlocal
pushd "%~dp0" || exit /b 1
set "OUT=SIS-Phone.apk"
if exist "%OUT%" goto verify
copy /b partaa+partab+partac "%OUT%" >nul || goto fail
:verify
powershell -NoProfile -Command "if ((Get-FileHash -LiteralPath 'SIS-Phone.apk' -Algorithm SHA256 -ErrorAction Stop).Hash -ne 'b60ede3cfacf9708e54bc853e9e27f2c8094c800f0870bc4f580eee2525e2799') { exit 1 }" || goto fail
echo SIS-Phone.apk verified.
popd
exit /b 0
:fail
echo Could not verify the APK. Do not install. Extract a fresh copy of the ZIP.
popd
exit /b 1
