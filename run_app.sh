#!/bin/bash

# Set Java 17
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home
export PATH=$JAVA_HOME/bin:$PATH

echo "Using Java:"
java -version

echo ""
echo "Starting Spring Boot Application..."
echo "Database: logistics_platform"
echo "User: harsh"
echo ""

cd "$(dirname "$0")"
./mvnw spring-boot:run


