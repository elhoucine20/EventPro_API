#!/bin/bash
set -e

# EC2 configuration
EC2_USER="ubuntu"
EC2_HOST="ec2-51-20-187-230.eu-north-1.compute.amazonaws.com"
KEY_PATH="/c/Users/Youcode/Documents/eventpro-key.pem"
JAR_NAME="eventpro-api-1.0.0.jar"

echo "Building application..."
./mvnw clean package -DskipTests

echo "Uploading JAR to EC2..."
scp -i "$KEY_PATH" \
    "target/$JAR_NAME" \
    "$EC2_USER@$EC2_HOST:/home/ubuntu/$JAR_NAME"

echo "Restarting application..."
ssh -i "$KEY_PATH" "$EC2_USER@$EC2_HOST" \
    "sudo systemctl restart eventpro && sudo systemctl is-active eventpro"

echo "Deployment completed!"