@echo off
echo ========================================
echo    Design Patterns - Test Suite
echo ========================================
echo.

if "%1"=="all" goto :run_all
if "%1"=="creation" goto :run_creation
if "%1"=="structural" goto :run_structural
if "%1"=="behavioral" goto :run_behavioral
if "%1"=="single" goto :run_single
goto :menu

:menu
echo Choisissez le type de test a executer:
echo.
echo [1] Tous les tests (all)
echo [2] Tests de creation (creation)
echo [3] Tests structurels (structural)
echo [4] Tests comportementaux (behavioral)
echo [5] Test unique (single)
echo [6] Quitter
echo.
set /p choice="Votre choix (1-6): "

if "%choice%"=="1" goto :run_all
if "%choice%"=="2" goto :run_creation
if "%choice%"=="3" goto :run_structural
if "%choice%"=="4" goto :run_behavioral
if "%choice%"=="5" goto :run_single
if "%choice%"=="6" goto :quit
goto :menu

:run_all
echo.
echo Execution de tous les tests...
echo.
mvn test
goto :end

:run_creation
echo.
echo Execution des tests de creation...
echo.
mvn test -Dtest="*creation*"
goto :end

:run_structural
echo.
echo Execution des tests structurels...
echo.
mvn test -Dtest="*structural*"
goto :end

:run_behavioral
echo.
echo Execution des tests comportementaux...
echo.
mvn test -Dtest="*behavioral*"
goto :end

:run_single
echo.
set /p test_name="Nom du test a executer (ex: SingletonTest): "
echo.
echo Execution du test %test_name%...
echo.
mvn test -Dtest=%test_name%
goto :end

:quit
echo.
echo Au revoir!
goto :end

:end
echo.
echo ========================================
echo    Tests termines
echo ========================================
pause
