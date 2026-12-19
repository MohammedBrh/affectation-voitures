@echo off
rem Construit le jar complet (Angular + Spring Boot) : backend\target\affectation-voitures.jar
cd /d "%~dp0frontend" || exit /b 1
call npm ci --no-audit --no-fund || exit /b 1
call npx ng build || exit /b 1
cd /d "%~dp0backend" || exit /b 1
call mvn -B -DskipTests package || exit /b 1
if not exist "%~dp0dist" mkdir "%~dp0dist"
copy /y target\affectation-voitures.jar "%~dp0dist\" >nul
echo.
echo Jar pret : backend\target\affectation-voitures.jar
echo Lancement : java -jar backend\target\affectation-voitures.jar
