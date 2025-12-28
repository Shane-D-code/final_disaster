#!/bin/bash
# Render build script for Spring Boot backend

echo "🔨 Building Spring Boot Backend..."

# Install Maven if not present
if ! command -v mvn &> /dev/null; then
    echo "📦 Installing Maven..."
    wget https://archive.apache.org/dist/maven/maven-3/3.9.5/binaries/apache-maven-3.9.5-bin.tar.gz
    tar xzvf apache-maven-3.9.5-bin.tar.gz
    export PATH=$PWD/apache-maven-3.9.5/bin:$PATH
fi

# Build the application
echo "🏗️ Running Maven build..."
mvn clean package -DskipTests

echo "✅ Build complete!"
