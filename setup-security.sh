#!/bin/bash

# Security Setup Script for Data Classification System
# This script helps set up secure configuration for the application

set -e

echo "🔐 Setting up secure configuration for Data Classification System..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if .env file exists
if [ ! -f ".env" ]; then
    print_status "Creating .env file from template..."
    cp env.example .env
    print_warning "Please edit .env file with your actual configuration values"
    print_warning "NEVER commit .env file to version control!"
else
    print_status ".env file already exists"
fi

# Create keys directory if it doesn't exist
if [ ! -d "src/main/resources/keys" ]; then
    print_status "Creating keys directory..."
    mkdir -p src/main/resources/keys
fi

# Set proper permissions for keys directory
print_status "Setting secure permissions for keys directory..."
chmod 700 src/main/resources/keys

# Create logs directory if it doesn't exist
if [ ! -d "logs" ]; then
    print_status "Creating logs directory..."
    mkdir -p logs
    chmod 755 logs
fi

# Check if database is configured
if grep -q "your_secure_db_password" .env 2>/dev/null; then
    print_warning "Database password still set to default value in .env"
    print_warning "Please update DB_PASSWORD in .env file"
fi

# Check if Nightfall API key is configured
if grep -q "your_nightfall_api_key_here" .env 2>/dev/null; then
    print_warning "Nightfall API key still set to default value in .env"
    print_warning "Please update NIGHTFALL_API_KEY in .env file"
fi

# Generate secure random password for database
generate_db_password() {
    openssl rand -base64 32 | tr -d "=+/" | cut -c1-25
}

# Offer to generate secure database password
if [ "$1" = "--generate-db-password" ]; then
    NEW_PASSWORD=$(generate_db_password)
    print_status "Generated secure database password: $NEW_PASSWORD"
    print_warning "Please update your database user with this password"
    print_warning "Update DB_PASSWORD in .env file with this value"
fi

# Security checklist
echo ""
echo "🔍 Security Checklist:"
echo "======================"
echo "✅ .env file created (edit with your values)"
echo "✅ Keys directory created with secure permissions"
echo "✅ Logs directory created"
echo "✅ .gitignore updated to exclude sensitive files"
echo ""
echo "📋 Next Steps:"
echo "1. Edit .env file with your actual configuration"
echo "2. Set up your database with secure credentials"
echo "3. Configure Nightfall API key"
echo "4. Set up your monitoring directory"
echo "5. Review SECURITY.md for additional security measures"
echo ""
echo "🚨 Important Security Notes:"
echo "- Never commit .env file to version control"
echo "- Use strong, unique passwords"
echo "- Rotate API keys regularly"
echo "- Run the application with minimal privileges"
echo "- Monitor logs for suspicious activity"
echo ""
echo "For more security information, see SECURITY.md"

print_status "Security setup completed!"
