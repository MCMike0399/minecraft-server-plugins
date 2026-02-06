#!/bin/bash

# Minecraft Server Start Script
# This script builds your plugin and starts the Minecraft server

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
PLUGIN_DIR="$PROJECT_ROOT/plugins/my-custom-plugin"

echo "=== Minecraft Development Server ==="

# Check if Docker is available
if ! command -v docker &> /dev/null; then
    echo "Error: Docker is not installed. Please run jenkins/jenkins-setup.sh first."
    exit 1
fi

# Build the plugin first
echo "Building plugin..."
cd "$PLUGIN_DIR"

if command -v mvn &> /dev/null; then
    mvn clean package -DskipTests
else
    echo "Maven not found. Using Docker to build..."
    docker run --rm -v "$PLUGIN_DIR":/app -w /app maven:3.9-eclipse-temurin-17 mvn clean package -DskipTests
fi

echo "Plugin built successfully!"

# Start Minecraft server
echo "Starting Minecraft server..."
cd "$SCRIPT_DIR"
docker-compose up -d

echo ""
echo "=== Server Started ==="
echo "Connect to: $(curl -s ifconfig.me 2>/dev/null || echo 'your-server-ip'):25565"
echo ""
echo "Useful commands:"
echo "  docker logs -f minecraft-server    # View server logs"
echo "  docker exec -i minecraft-server rcon-cli   # Access RCON console"
echo "  docker-compose -f server/docker-compose.yml down  # Stop server"
