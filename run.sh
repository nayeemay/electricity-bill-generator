#!/bin/bash

# Navigate to script directory
cd "$(dirname "$0")"

echo "=================================================="
echo "    Electricity Bill Generator Build & Run        "
echo "=================================================="

# Create target directory for compilation output
mkdir -p bin

# Compile Java files
echo "Compiling project source files..."
javac -d bin \
      -cp "lib/mysql-connector-j-8.4.0.jar:." \
      src/main/java/com/electricity/model/*.java \
      src/main/java/com/electricity/db/*.java \
      src/main/java/com/electricity/dao/*.java \
      src/main/java/com/electricity/gui/*.java \
      src/main/java/com/electricity/Main.java

if [ $? -eq 0 ]; then
    echo "Build Succeeded!"
    echo "Launching application..."
    java -cp "bin:lib/mysql-connector-j-8.4.0.jar:." com.electricity.Main
else
    echo "Build Failed! Please check compilation errors."
    exit 1
fi
