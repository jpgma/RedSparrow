@echo off
rem Publishes the landing page on the phone (Galaxy A14, Termux) over SSH.
rem   run.bat deploy    builds the signed APK and the page, sends both and checks the public address
rem   run.bat status    is the server up?
rem SSH profile shared by the phone's apps: %LOCALAPPDATA%\jpgma\a14.env (created by ..\..\Environment\run.bat).
chcp 65001 >nul
setlocal
cd /d "%~dp0"
set "SSH_FILE=%LOCALAPPDATA%\jpgma\a14.env"
set "SSH_EXE=%SystemRoot%\System32\OpenSSH\ssh.exe"
set "REMOTE=sh redsparrow/deploy/remote-termux.sh"
set "APK=..\RedSparrow\app\build\outputs\apk\release\app-release.apk"
set "HEALTH=https://redsparrow.jpgmaraujo.com.br/health"

if not exist "%SSH_FILE%" (
  echo %SSH_FILE% does not exist. In the Environment repository: run.bat perfil
  exit /b 2
)
for /f "usebackq tokens=1* delims==" %%a in ("%SSH_FILE%") do set "%%a=%%b"
set "TARGET=%S_USER%@%S_HOST%"
set "SSH_OPTS=-p %S_PORT% -o StrictHostKeyChecking=accept-new -o ConnectTimeout=10 -o BatchMode=yes"
if defined S_KEY set "SSH_OPTS=%SSH_OPTS% -i "%S_KEY%" -o IdentitiesOnly=yes"

if /i "%~1"=="deploy" goto :deploy
if /i "%~1"=="status" goto :status
echo Usage: run.bat deploy ^| status
exit /b 2

:status
"%SSH_EXE%" %SSH_OPTS% %TARGET% "%REMOTE% status"
exit /b %errorlevel%

:deploy
if not exist "..\RedSparrow\keystore.properties" (
  echo ..\RedSparrow\keystore.properties is missing: without it the APK is not signed. See the README.
  goto :fail
)
call ..\RedSparrow\gradlew.bat -p ..\RedSparrow testDebugUnitTest assembleRelease
if errorlevel 1 goto :fail
python build.py --apk "%APK%"
if errorlevel 1 goto :fail
"%SSH_EXE%" %SSH_OPTS% %TARGET% "mkdir -p redsparrow/deploy && rm -rf redsparrow/app.novo && mkdir redsparrow/app.novo"
if errorlevel 1 goto :fail
tar --format ustar -cf - -C deploy . | "%SSH_EXE%" %SSH_OPTS% %TARGET% "tar -xf - -C redsparrow/deploy"
if errorlevel 1 goto :fail
tar --format ustar -cf - -C dist . | "%SSH_EXE%" %SSH_OPTS% %TARGET% "tar -xf - -C redsparrow/app.novo"
if errorlevel 1 goto :fail
"%SSH_EXE%" %SSH_OPTS% %TARGET% "%REMOTE% deploy"
if errorlevel 1 goto :fail
curl.exe -fsS --max-time 15 %HEALTH%
if errorlevel 1 (
  echo The phone is serving the page, but %HEALTH% did not answer. Check the tunnel and the DNS.
  exit /b 1
)
exit /b 0

:fail
echo.
echo run.bat FAILED at the step above.
exit /b 1
