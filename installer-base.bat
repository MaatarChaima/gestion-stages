@echo off
title Installer la base portail_stages
rem Importe bd\portail_stages.sql dans MySQL (demarrer MySQL dans XAMPP avant)
cd /d "%~dp0"

set "MYSQL="
for %%M in (D:\xampp\mysql\bin\mysql.exe D:\xampp82\mysql\bin\mysql.exe C:\xampp\mysql\bin\mysql.exe) do (
	if not defined MYSQL if exist "%%M" set "MYSQL=%%M"
)
if not defined MYSQL (
	echo mysql.exe est introuvable.
	pause
	exit /b 1
)

echo Les donnees actuelles de la base portail_stages seront remplacees.
choice /c ON /m "Continuer (O = oui, N = non)"
if errorlevel 2 exit /b

"%MYSQL%" -u root --default-character-set=utf8mb4 < bd\portail_stages.sql
if errorlevel 1 (
	echo.
	echo Echec : verifier que MySQL est demarre dans XAMPP.
) else (
	echo.
	echo Base installee. Tous les comptes ont le mot de passe 123.
)
pause
