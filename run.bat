@echo off
set JAVA_HOME=C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot
set PATH=%JAVA_HOME%\bin;%PATH%
set FX_PATH=d:\javafx\javafx-sdk-21.0.5\lib
set CP=out;lib\mysql-connector-j-8.0.33.jar;lib\druid-1.2.20.jar;lib\poi-5.2.5.jar;lib\poi-ooxml-5.2.5.jar;lib\poi-ooxml-lite-5.2.5.jar;lib\xmlbeans-5.1.1.jar;lib\commons-collections4-4.4.jar;lib\commons-compress-1.26.1.jar;lib\commons-io-2.15.1.jar;lib\log4j-api-2.22.1.jar;lib\log4j-core-2.22.1.jar

echo === Start ===
java --module-path "%FX_PATH%" --add-modules javafx.controls,javafx.fxml -cp "%CP%" hotel.Main
pause
