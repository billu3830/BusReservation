@echo off
echo Compiling application...
javac --module-path "C:\Users\hp\Downloads\openjfx-25.0.1_windows-x64_bin-sdk (1)\javafx-sdk-25.0.1\lib" --add-modules javafx.controls,javafx.fxml -cp ".;C:\Users\hp\Downloads\mysql-connector-j-9.5.0\mysql-connector-j-9.5.0\mysql-connector-j-9.5.0.jar" -d bin src\application\*.java src\application\model\*.java src\application\controller\*.java src\application\database\*.java

echo Running application...
java --module-path "C:\Users\hp\Downloads\openjfx-25.0.1_windows-x64_bin-sdk (1)\javafx-sdk-25.0.1\lib" --add-modules javafx.controls,javafx.fxml -cp "bin;C:\Users\hp\Downloads\mysql-connector-j-9.5.0\mysql-connector-j-9.5.0\mysql-connector-j-9.5.0.jar" application.Main
pause
