@echo off
setlocal DisableDelayedExpansion
set "ALTERMON_GODOT=%~dp0tools\godot\Godot_v4.5.1-stable_win64.exe"
set "ALTERMON_CONSOLE=%~dp0tools\godot\Godot_v4.5.1-stable_win64_console.exe"
set "ALTERMON_IMPORT_LOG=%~dp0artifacts\launch-import.log"
if not exist "%ALTERMON_GODOT%" (
  echo Godot 4.5.1 est absent du dossier tools\godot.
  echo Consultez README.md pour lancer le projet avec votre installation.
  pause
  exit /b 1
)
if not exist "%ALTERMON_CONSOLE%" (
  echo Godot 4.5.1 console est absent du dossier tools\godot.
  pause
  exit /b 1
)
if not exist "%~dp0artifacts\" mkdir "%~dp0artifacts"
if not exist "%~dp0artifacts\" (
  echo Impossible de creer le dossier artifacts pour les journaux.
  pause
  exit /b 1
)
"%ALTERMON_CONSOLE%" --headless --editor --path "%~dp0." --quit --log-file "%ALTERMON_IMPORT_LOG%"
if errorlevel 1 (
  echo L'import a echoue. Consultez artifacts\launch-import.log.
  pause
  exit /b 1
)
if not exist "%ALTERMON_IMPORT_LOG%" (
  echo Le journal d'import est introuvable. Le lancement est interrompu.
  pause
  exit /b 1
)
findstr /c:"SCRIPT ERROR:" /c:"ERROR:" /c:"Parse Error:" "%ALTERMON_IMPORT_LOG%" >nul
if errorlevel 2 (
  echo Impossible de verifier le journal d'import. Le lancement est interrompu.
  pause
  exit /b 1
)
if not errorlevel 1 (
  echo L'import contient des erreurs. Consultez artifacts\launch-import.log.
  pause
  exit /b 1
)
rem FINDSTR returns 1 for a clean log; START can preserve that value on success.
ver >nul
start "Altermon 3D" "%ALTERMON_GODOT%" --path "%~dp0." --log-file "%~dp0artifacts\launch-game.log"
if errorlevel 1 (
  echo Le jeu n'a pas pu demarrer. Consultez artifacts\launch-game.log.
  pause
  exit /b 1
)
exit /b 0
