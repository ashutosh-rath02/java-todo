@echo off
echo Building Java Todo App (Enterprise Edition)...

REM Check if Maven is available
where mvn >nul 2>nul
if %errorlevel% equ 0 (
    echo Using Maven build...
    mvn clean compile
    
    if %errorlevel% equ 0 (
        echo Build successful!
        echo.
        echo Choose an option:
        echo 1. Run Console Version
        echo 2. Run Web Server Version
        echo 3. Run Tests
        echo 4. Package Application
        echo.
        set /p choice="Enter your choice (1-4): "
        
        if "%choice%"=="1" (
            echo Starting Console Todo App...
            mvn exec:java -Dexec.mainClass="com.todoapp.TodoConsoleApp"
        ) else if "%choice%"=="2" (
            echo Starting Web Server...
            echo Open your browser and go to: http://localhost:8080
            mvn exec:java -Dexec.mainClass="com.todoapp.TodoWebServer"
        ) else if "%choice%"=="3" (
            echo Running Tests...
            mvn test
        ) else if "%choice%"=="4" (
            echo Packaging Application...
            mvn package
            echo Package created in target/todo-app.jar
        ) else (
            echo Invalid choice. Starting Console version...
            mvn exec:java -Dexec.mainClass="com.todoapp.TodoConsoleApp"
        )
    ) else (
        echo Build failed!
        pause
    )
) else (
    echo Maven not found. Using manual compilation...
    echo Compiling Java files...
    
    REM Create classpath
    set CLASSPATH=.
    
    REM Compile all Java files
    javac -cp %CLASSPATH% -d target/classes src/main/java/com/todoapp/domain/*.java
    javac -cp %CLASSPATH% -d target/classes src/main/java/com/todoapp/dto/*.java
    javac -cp %CLASSPATH% -d target/classes src/main/java/com/todoapp/exception/*.java
    javac -cp %CLASSPATH% -d target/classes src/main/java/com/todoapp/repository/*.java
    javac -cp %CLASSPATH% -d target/classes src/main/java/com/todoapp/service/*.java
    javac -cp %CLASSPATH% -d target/classes src/main/java/com/todoapp/controller/*.java
    javac -cp %CLASSPATH% -d target/classes src/main/java/com/todoapp/config/*.java
    javac -cp %CLASSPATH% -d target/classes src/main/java/com/todoapp/*.java
    
    if %errorlevel% equ 0 (
        echo Compilation successful!
        echo.
        echo Choose an option:
        echo 1. Run Console Version
        echo 2. Run Web Server Version
        echo.
        set /p choice="Enter your choice (1-2): "
        
        if "%choice%"=="1" (
            echo Starting Console Todo App...
            java -cp target/classes com.todoapp.TodoConsoleApp
        ) else if "%choice%"=="2" (
            echo Starting Web Server...
            echo Open your browser and go to: http://localhost:8080
            java -cp target/classes com.todoapp.TodoWebServer
        ) else (
            echo Invalid choice. Starting Console version...
            java -cp target/classes com.todoapp.TodoConsoleApp
        )
    ) else (
        echo Compilation failed!
        pause
    )
)

