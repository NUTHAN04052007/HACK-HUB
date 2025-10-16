#!/bin/bash

# HackHub Deployment Script
# This script automates the deployment process for HackHub application

set -e  # Exit on any error

# Configuration
APP_NAME="HackHub"
VERSION="1.0.0"
DOCKER_IMAGE="hackhub:${VERSION}"
DEPLOYMENT_DIR="/opt/hackhub"
LOG_FILE="/var/log/hackhub-deploy.log"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Logging function
log() {
    echo -e "${BLUE}[$(date +'%Y-%m-%d %H:%M:%S')]${NC} $1" | tee -a "$LOG_FILE"
}

error() {
    echo -e "${RED}[ERROR]${NC} $1" | tee -a "$LOG_FILE"
    exit 1
}

success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1" | tee -a "$LOG_FILE"
}

warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1" | tee -a "$LOG_FILE"
}

# Check if running as root
check_root() {
    if [[ $EUID -eq 0 ]]; then
        warning "Running as root. Consider using a non-root user for security."
    fi
}

# Check system requirements
check_requirements() {
    log "Checking system requirements..."
    
    # Check Java
    if ! command -v java &> /dev/null; then
        error "Java is not installed. Please install Java 17 or higher."
    fi
    
    java_version=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
    if [[ $java_version -lt 17 ]]; then
        error "Java 17 or higher is required. Current version: $java_version"
    fi
    
    # Check Docker (optional)
    if command -v docker &> /dev/null; then
        log "Docker found: $(docker --version)"
    else
        warning "Docker not found. Docker deployment will not be available."
    fi
    
    # Check Maven (for building from source)
    if command -v mvn &> /dev/null; then
        log "Maven found: $(mvn --version | head -n1)"
    else
        warning "Maven not found. Building from source will not be available."
    fi
    
    success "System requirements check completed."
}

# Create deployment directory
setup_directories() {
    log "Setting up deployment directories..."
    
    sudo mkdir -p "$DEPLOYMENT_DIR"/{app,data,logs,config,backup}
    sudo chown -R $USER:$USER "$DEPLOYMENT_DIR"
    
    success "Deployment directories created at $DEPLOYMENT_DIR"
}

# Build application
build_application() {
    log "Building HackHub application..."
    
    if [[ ! -f "pom.xml" ]]; then
        error "pom.xml not found. Please run this script from the project root directory."
    fi
    
    # Clean and build
    mvn clean package -DskipTests
    
    if [[ $? -eq 0 ]]; then
        success "Application built successfully."
    else
        error "Failed to build application."
    fi
}

# Deploy application files
deploy_files() {
    log "Deploying application files..."
    
    # Copy JAR file
    cp target/hackathon-finder-*.jar "$DEPLOYMENT_DIR/app/hackhub.jar"
    
    # Copy resources
    cp -r src/main/resources/* "$DEPLOYMENT_DIR/app/"
    
    # Copy configuration files
    cp deployment/config/* "$DEPLOYMENT_DIR/config/" 2>/dev/null || true
    
    # Create startup script
    cat > "$DEPLOYMENT_DIR/app/start.sh" << 'EOF'
#!/bin/bash
cd "$(dirname "$0")"
java -jar hackhub.jar "$@"
EOF
    chmod +x "$DEPLOYMENT_DIR/app/start.sh"
    
    success "Application files deployed."
}

# Setup systemd service
setup_service() {
    log "Setting up systemd service..."
    
    sudo tee /etc/systemd/system/hackhub.service > /dev/null << EOF
[Unit]
Description=HackHub Application
After=network.target

[Service]
Type=simple
User=$USER
WorkingDirectory=$DEPLOYMENT_DIR/app
ExecStart=$DEPLOYMENT_DIR/app/start.sh
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal
SyslogIdentifier=hackhub

[Install]
WantedBy=multi-user.target
EOF

    sudo systemctl daemon-reload
    sudo systemctl enable hackhub
    
    success "Systemd service configured."
}

# Docker deployment
deploy_docker() {
    log "Deploying with Docker..."
    
    if ! command -v docker &> /dev/null; then
        error "Docker is not installed."
    fi
    
    # Build Docker image
    docker build -t "$DOCKER_IMAGE" -f deployment/docker/Dockerfile .
    
    # Stop existing container
    docker stop hackhub-app 2>/dev/null || true
    docker rm hackhub-app 2>/dev/null || true
    
    # Run new container
    docker run -d \
        --name hackhub-app \
        --restart unless-stopped \
        -v hackhub-data:/app/data \
        -p 8080:8080 \
        "$DOCKER_IMAGE"
    
    success "Docker deployment completed."
}

# Database setup
setup_database() {
    log "Setting up database..."
    
    # Create database directory
    mkdir -p "$DEPLOYMENT_DIR/data"
    
    # Initialize database (will be done by application on first run)
    log "Database will be initialized on first application startup."
    
    success "Database setup completed."
}

# Create backup script
create_backup_script() {
    log "Creating backup script..."
    
    cat > "$DEPLOYMENT_DIR/backup/backup.sh" << 'EOF'
#!/bin/bash
BACKUP_DIR="/opt/hackhub/backup"
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="hackhub_backup_$DATE.tar.gz"

# Create backup
tar -czf "$BACKUP_DIR/$BACKUP_FILE" \
    -C /opt/hackhub \
    data/ \
    config/ \
    app/

# Keep only last 7 backups
find "$BACKUP_DIR" -name "hackhub_backup_*.tar.gz" -type f -mtime +7 -delete

echo "Backup created: $BACKUP_FILE"
EOF

    chmod +x "$DEPLOYMENT_DIR/backup/backup.sh"
    
    # Add to crontab for daily backups
    (crontab -l 2>/dev/null; echo "0 2 * * * $DEPLOYMENT_DIR/backup/backup.sh") | crontab -
    
    success "Backup script created and scheduled."
}

# Main deployment function
deploy() {
    local deployment_type=${1:-"standard"}
    
    log "Starting HackHub deployment (type: $deployment_type)..."
    
    check_root
    check_requirements
    setup_directories
    
    case $deployment_type in
        "docker")
            deploy_docker
            ;;
        "standard"|*)
            build_application
            deploy_files
            setup_service
            setup_database
            create_backup_script
            ;;
    esac
    
    success "HackHub deployment completed successfully!"
    log "Application deployed to: $DEPLOYMENT_DIR"
    log "Logs will be available at: $LOG_FILE"
    
    if [[ $deployment_type == "standard" ]]; then
        log "To start the service: sudo systemctl start hackhub"
        log "To check status: sudo systemctl status hackhub"
        log "To view logs: journalctl -u hackhub -f"
    fi
}

# Uninstall function
uninstall() {
    log "Uninstalling HackHub..."
    
    # Stop and disable service
    sudo systemctl stop hackhub 2>/dev/null || true
    sudo systemctl disable hackhub 2>/dev/null || true
    sudo rm -f /etc/systemd/system/hackhub.service
    sudo systemctl daemon-reload
    
    # Remove Docker containers and images
    docker stop hackhub-app 2>/dev/null || true
    docker rm hackhub-app 2>/dev/null || true
    docker rmi "$DOCKER_IMAGE" 2>/dev/null || true
    
    # Remove deployment directory
    read -p "Remove all application data? (y/N): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        sudo rm -rf "$DEPLOYMENT_DIR"
        success "Application data removed."
    fi
    
    # Remove crontab entry
    crontab -l 2>/dev/null | grep -v "$DEPLOYMENT_DIR/backup/backup.sh" | crontab -
    
    success "HackHub uninstalled."
}

# Show usage
usage() {
    echo "Usage: $0 [COMMAND] [OPTIONS]"
    echo ""
    echo "Commands:"
    echo "  deploy [standard|docker]  Deploy HackHub application"
    echo "  uninstall                 Remove HackHub installation"
    echo "  backup                    Create manual backup"
    echo "  restore <backup_file>     Restore from backup"
    echo "  status                    Show application status"
    echo "  logs                      Show application logs"
    echo ""
    echo "Examples:"
    echo "  $0 deploy                 # Standard deployment"
    echo "  $0 deploy docker          # Docker deployment"
    echo "  $0 uninstall              # Remove installation"
}

# Handle command line arguments
case "${1:-}" in
    "deploy")
        deploy "${2:-standard}"
        ;;
    "uninstall")
        uninstall
        ;;
    "backup")
        "$DEPLOYMENT_DIR/backup/backup.sh"
        ;;
    "restore")
        if [[ -z "${2:-}" ]]; then
            error "Please specify backup file to restore."
        fi
        tar -xzf "$2" -C "$DEPLOYMENT_DIR"
        success "Backup restored."
        ;;
    "status")
        if systemctl is-active --quiet hackhub; then
            success "HackHub is running."
        else
            warning "HackHub is not running."
        fi
        ;;
    "logs")
        journalctl -u hackhub -f
        ;;
    "help"|"-h"|"--help")
        usage
        ;;
    *)
        usage
        exit 1
        ;;
esac