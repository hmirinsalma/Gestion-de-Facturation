@echo off
echo ========================================
echo        LANCEMENT DE FACTURIX
echo ========================================
echo.

REM Définir JAVA_HOME pour Java 21
set JAVA_HOME=C:\Program Files\Java\jdk-21

echo Java trouvé dans: %JAVA_HOME%
echo.

REM Vérifier si Maven wrapper existe
if not exist "mvnw.cmd" (
    echo ERREUR: mvnw.cmd non trouvé!
    echo Assurez-vous d'être dans le bon répertoire.
    pause
    exit /b 1
)

echo Compilation et lancement de l'application...
echo.

REM Lancer l'application avec Maven
call mvnw.cmd clean javafx:run

echo.
echo ========================================
echo     APPLICATION FERMÉE
echo ========================================
pause