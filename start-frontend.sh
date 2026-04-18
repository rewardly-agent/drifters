#!/bin/bash

echo "Starting Reward Platform Frontend..."
cd frontend

if command -v python3 &> /dev/null; then
    echo "Starting Python HTTP server on port 3000..."
    python3 -m http.server 3000
elif command -v python &> /dev/null; then
    echo "Starting Python HTTP server on port 3000..."
    python -m http.server 3000
else
    echo "Python is not installed. Please install Python or open frontend/login.html manually."
    exit 1
fi
