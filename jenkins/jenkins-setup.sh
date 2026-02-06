#!/bin/bash

# Jenkins Setup Script for Minecraft Plugin Development
# Run this script to start Jenkins

set -e

echo "=== Minecraft Jenkins Server Setup ==="

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    echo "Docker is not installed. Installing Docker..."
    sudo yum update -y
    sudo yum install -y docker
    sudo systemctl start docker
    sudo systemctl enable docker
    sudo usermod -aG docker $USER
    echo "Docker installed. You may need to log out and back in for group changes."
fi

# Check if Docker Compose is installed
if ! command -v docker-compose &> /dev/null; then
    echo "Docker Compose is not installed. Installing..."
    sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
    sudo chmod +x /usr/local/bin/docker-compose
    echo "Docker Compose installed."
fi

# Start Jenkins
echo "Starting Jenkins..."
cd "$(dirname "$0")"
docker-compose up -d

echo ""
echo "=== Jenkins Started ==="
echo "Access Jenkins at: http://$(curl -s ifconfig.me):8080"
echo ""
echo "To get the initial admin password, run:"
echo "  docker exec minecraft-jenkins cat /var/jenkins_home/secrets/initialAdminPassword"
echo ""
echo "Recommended Jenkins plugins to install:"
echo "  - Pipeline"
echo "  - Git"
echo "  - Maven Integration"
echo "  - JUnit"
echo "  - Blue Ocean (optional, nice UI)"
