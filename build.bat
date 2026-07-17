@echo off
set JAVA_HOME=C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot
set PATH=%JAVA_HOME%\bin;%PATH%
set FX_PATH=d:\javafx\javafx-sdk-21.0.5\lib
set CP=out;lib\mysql-connector-j-8.0.33.jar;lib\druid-1.2.20.jar;lib\poi-5.2.5.jar;lib\poi-ooxml-5.2.5.jar;lib\poi-ooxml-lite-5.2.5.jar;lib\xmlbeans-5.1.1.jar;lib\commons-collections4-4.4.jar;lib\commons-compress-1.26.1.jar;lib\commons-io-2.15.1.jar;lib\log4j-api-2.22.1.jar;lib\log4j-core-2.22.1.jar

echo === Build ===
rmdir /s /q out 2>nul
mkdir out

echo [1/5] entity...
javac -d out src\hotel\entity\*.java
if %ERRORLEVEL% neq 0 goto fail

echo [2/5] dao...
javac --module-path "%FX_PATH%" --add-modules javafx.controls,javafx.fxml -cp "%CP%" -d out src\hotel\dao\*.java
if %ERRORLEVEL% neq 0 goto fail

echo [3/5] service...
javac -cp "%CP%" -d out src\hotel\service\*.java
if %ERRORLEVEL% neq 0 goto fail

echo [4/5] ui...
javac --module-path "%FX_PATH%" --add-modules javafx.controls,javafx.fxml -cp "%CP%" -d out src\hotel\ui\*.java
if %ERRORLEVEL% neq 0 goto fail

echo [5/5] Main...
javac --module-path "%FX_PATH%" --add-modules javafx.controls,javafx.fxml -cp "%CP%" -d out src\hotel\Main.java
if %ERRORLEVEL% neq 0 goto fail

echo === Build OK ===
pause
exit /b 0

:fail
echo === Build FAILED ===
pause
exit /b 1
