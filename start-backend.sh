#!/bin/bash

echo "Starting Reward Platform Backend..."
cd backend

if ! command -v mvn &> /dev/null; then
    echo "Maven is not installed. Please install Maven first."
    exit 1
fi

echo "Building the application..."
mvn clean install

echo "Starting Spring Boot application on port 8080..."
mvn spring-boot:run
