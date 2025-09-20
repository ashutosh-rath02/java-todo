#!/bin/bash
echo "Building Java Todo App (Enterprise Edition)..."

# Check if Maven is available
if command -v mvn &> /dev/null; then
    echo "Using Maven build..."
    mvn clean compile
    
    if [ $? -eq 0 ]; then
        echo "Build successful!"
        echo
        echo "Choose an option:"
        echo "1. Run Console Version"
        echo "2. Run Web Server Version"
        echo "3. Run Tests"
        echo "4. Package Application"
        echo
        read -p "Enter your choice (1-4): " choice
        
        case $choice in
            1)
                echo "Starting Console Todo App..."
                mvn exec:java -Dexec.mainClass="com.todoapp.TodoConsoleApp"
                ;;
            2)
                echo "Starting Web Server..."
                echo "Open your browser and go to: http://localhost:8080"
                mvn exec:java -Dexec.mainClass="com.todoapp.TodoWebServer"
                ;;
            3)
                echo "Running Tests..."
                mvn test
                ;;
            4)
                echo "Packaging Application..."
                mvn package
                echo "Package created in target/todo-app.jar"
                ;;
            *)
                echo "Invalid choice. Starting Console version..."
                mvn exec:java -Dexec.mainClass="com.todoapp.TodoConsoleApp"
                ;;
        esac
    else
        echo "Build failed!"
        exit 1
    fi
else
    echo "Maven not found. Using manual compilation..."
    echo "Compiling Java files..."
    
    # Create directories
    mkdir -p target/classes
    
    # Compile all Java files
    javac -cp . -d target/classes src/main/java/com/todoapp/domain/*.java
    javac -cp . -d target/classes src/main/java/com/todoapp/dto/*.java
    javac -cp . -d target/classes src/main/java/com/todoapp/exception/*.java
    javac -cp . -d target/classes src/main/java/com/todoapp/repository/*.java
    javac -cp . -d target/classes src/main/java/com/todoapp/service/*.java
    javac -cp . -d target/classes src/main/java/com/todoapp/controller/*.java
    javac -cp . -d target/classes src/main/java/com/todoapp/config/*.java
    javac -cp . -d target/classes src/main/java/com/todoapp/*.java
    
    if [ $? -eq 0 ]; then
        echo "Compilation successful!"
        echo
        echo "Choose an option:"
        echo "1. Run Console Version"
        echo "2. Run Web Server Version"
        echo
        read -p "Enter your choice (1-2): " choice
        
        case $choice in
            1)
                echo "Starting Console Todo App..."
                java -cp target/classes com.todoapp.TodoConsoleApp
                ;;
            2)
                echo "Starting Web Server..."
                echo "Open your browser and go to: http://localhost:8080"
                java -cp target/classes com.todoapp.TodoWebServer
                ;;
            *)
                echo "Invalid choice. Starting Console version..."
                java -cp target/classes com.todoapp.TodoConsoleApp
                ;;
        esac
    else
        echo "Compilation failed!"
        exit 1
    fi
fi
