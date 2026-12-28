@echo off
setlocal
set "ROOT_DIR=%~dp0"
set "SAVE_DIR=%ROOT_DIR%saves"
set "XP_RATE=%~1"
set "LAUNCH_ARGS="
if "%~1"=="--help" goto usage
if exist "%ROOT_DIR%.release-manifest.json" goto packaged_updater

set "WORLD_DIR=%ROOT_DIR%world-server"
set "WORLD_JAR=%ROOT_DIR%world-server\build\libs\world-server-2.0.12-all.jar"
set "CLIENT_JAR=%ROOT_DIR%client\build\libs\client-1.0.1-all.jar"
set "CACHE_DIR=%ROOT_DIR%game-cache"
if not exist "%CACHE_DIR%\main_file_cache.dat2" if exist "%ROOT_DIR%darkan-cache\main_file_cache.dat2" set "CACHE_DIR=%ROOT_DIR%darkan-cache"
set "JAVA_BIN=java"
if exist "%ROOT_DIR%world-server\.jdk24\bin\java.exe" set "JAVA_BIN=%ROOT_DIR%world-server\.jdk24\bin\java.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_BIN=%JAVA_HOME%\bin\java.exe"

if exist "%ROOT_DIR%world\world-server.jar" if exist "%ROOT_DIR%client.jar" (
  set "WORLD_DIR=%ROOT_DIR%world"
  set "WORLD_JAR=%ROOT_DIR%world\world-server.jar"
  set "CLIENT_JAR=%ROOT_DIR%client.jar"
  set "CACHE_DIR=%ROOT_DIR%cache"
  set "JAVA_BIN=%ROOT_DIR%runtime\bin\java.exe"
)
rem With no rate given, the server uses the rate saved in game via ::xprate (default 1x).
set "XP_RATE_ARG="
if "%~1"=="--host" goto launcher_args
if "%~1"=="--join" goto launcher_args
if "%~1"=="--smoke-test" goto launcher_args
if "%XP_RATE%"=="" goto valid_rate
set "INVALID_RATE="
for /f "delims=0123456789" %%A in ("%XP_RATE%") do set "INVALID_RATE=1"
if defined INVALID_RATE goto invalid_rate
if "%XP_RATE%"=="0" goto invalid_rate
set "XP_RATE_ARG=-Dlocalrs.xpRate=%XP_RATE%"
goto valid_rate

:invalid_rate
  call :usage
  exit /b 2

:usage
  echo Usage: run.bat [xp rate] or run.bat --host ^<friend IPv4^> or run.bat --join ^<host IPv4^> [port]
  echo Run without options to host or join from the title screen.
  exit /b 0

:launcher_args
  set "LAUNCH_ARGS=%*"

:valid_rate

if not exist "%WORLD_JAR%" (
  echo Offline game jars are missing. Run build-offline.bat first.
  exit /b 1
)
if not exist "%CLIENT_JAR%" (
  echo Offline game jars are missing. Run build-offline.bat first.
  exit /b 1
)
if not exist "%CACHE_DIR%\main_file_cache.dat2" (
  echo The game cache is missing from "%CACHE_DIR%".
  exit /b 1
)

if not exist "%SAVE_DIR%" mkdir "%SAVE_DIR%"
cd /d "%WORLD_DIR%"
"%JAVA_BIN%" -Xmx3g --enable-native-access=ALL-UNNAMED -Dio.netty.noUnsafe=true -Dlocalrs.singlePlayer=true -Dlocalrs.cache.path="%CACHE_DIR%" -Dlocalrs.save.path="%SAVE_DIR%" %XP_RATE_ARG% -cp "%WORLD_JAR%;%CLIENT_JAR%" com.rs.SinglePlayerLauncher %LAUNCH_ARGS%
exit /b %ERRORLEVEL%

:packaged_updater
if not exist "%ROOT_DIR%updater\python.exe" (
  echo The bundled updater is missing. Extract the complete Windows release.
  exit /b 1
)
if "%~1"=="--rollback" goto packaged_rollback
"%ROOT_DIR%updater\python.exe" -B "%ROOT_DIR%updater\install-update.py" launch --install "%ROOT_DIR%." -- %*
exit /b %ERRORLEVEL%

:packaged_rollback
"%ROOT_DIR%updater\python.exe" -B "%ROOT_DIR%updater\install-update.py" rollback --install "%ROOT_DIR%."
exit /b %ERRORLEVEL%
