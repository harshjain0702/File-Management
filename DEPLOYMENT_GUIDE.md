# File Management System - Deployment Guide

## Overview

This guide provides comprehensive instructions for deploying the File Management System in various environments, from local development to production.

## Prerequisites

### System Requirements
- **Java**: OpenJDK 17 or higher
- **Memory**: Minimum 2GB RAM, Recommended 4GB+
- **Storage**: Minimum 10GB free space
- **Network**: Ports 8080 (application), 5432 (PostgreSQL), 6379 (Redis)

### Software Dependencies
- **Maven**: 3.6+ (for building)
- **Docker**: 20.10+ (for containerized deployment)
- **Docker Compose**: 2.0+ (for multi-container deployment)

## Deployment Options

### 1. Local Development Setup

#### Option A: Using Docker Compose (Recommended)

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd file-management-system
   ```

2. **Start all services**
   ```bash
   docker-compose up -d
   ```

3. **Verify deployment**
   ```bash
   # Check application logs
   docker-compose logs app
   
   # Check if services are running
   docker-compose ps
   ```

4. **Access the application**
   - Application: http://localhost:8080/api
   - H2 Console: http://localhost:8080/api/h2-console
   - Database: jdbc:h2:mem:testdb (sa/password)

#### Option B: Manual Setup

1. **Start PostgreSQL**
   ```bash
   docker run -d --name postgres \
     -e POSTGRES_DB=filemanagement \
     -e POSTGRES_USER=filemanagement \
     -e POSTGRES_PASSWORD=password \
     -p 5432:5432 \
     postgres:15-alpine
   ```

2. **Start Redis**
   ```bash
   docker run -d --name redis \
     -p 6379:6379 \
     redis:7-alpine
   ```

3. **Build and run the application**
   ```bash
   mvn clean package
   java -jar target/file-management-system-1.0.0.jar
   ```

### 2. Production Deployment

#### Option A: Docker Compose (Recommended)

1. **Prepare production environment**
   ```bash
   # Create production directory
   mkdir -p /opt/filemanagement
   cd /opt/filemanagement
   
   # Copy application files
   cp -r /path/to/file-management-system/* .
   ```

2. **Configure environment variables**
   ```bash
   # Create .env file
   cat > .env << EOF
   DB_USERNAME=filemanagement
   DB_PASSWORD=secure_password_here
   REDIS_PASSWORD=redis_password_here
   JWT_SECRET=your_jwt_secret_key_here
   FILE_UPLOAD_DIR=/opt/filemanagement/uploads
   EOF
   ```

3. **Update docker-compose.yml for production**
   ```yaml
   version: '3.8'
   
   services:
     postgres:
       image: postgres:15-alpine
       container_name: filemanagement-postgres
       environment:
         POSTGRES_DB: filemanagement
         POSTGRES_USER: filemanagement
         POSTGRES_PASSWORD: ${DB_PASSWORD}
       ports:
         - "5432:5432"
       volumes:
         - postgres_data:/var/lib/postgresql/data
         - ./backups:/backups
       networks:
         - filemanagement-network
       restart: unless-stopped
   
     redis:
       image: redis:7-alpine
       container_name: filemanagement-redis
       ports:
         - "6379:6379"
       volumes:
         - redis_data:/data
       networks:
         - filemanagement-network
       restart: unless-stopped
   
     app:
       build: .
       container_name: filemanagement-app
       ports:
         - "8080:8080"
       environment:
         SPRING_PROFILES_ACTIVE: prod
         DB_USERNAME: filemanagement
         DB_PASSWORD: ${DB_PASSWORD}
         DB_HOST: postgres
         REDIS_HOST: redis
         REDIS_PORT: 6379
         JWT_SECRET: ${JWT_SECRET}
         FILE_UPLOAD_DIR: /app/uploads
       volumes:
         - ./uploads:/app/uploads
         - ./logs:/app/logs
       depends_on:
         - postgres
         - redis
       networks:
         - filemanagement-network
       restart: unless-stopped
   
   volumes:
     postgres_data:
     redis_data:
   
   networks:
     filemanagement-network:
       driver: bridge
   ```

4. **Deploy the application**
   ```bash
   # Load environment variables
   export $(cat .env | xargs)
   
   # Start services
   docker-compose up -d
   
   # Check status
   docker-compose ps
   docker-compose logs app
   ```

#### Option B: Manual Production Setup

1. **Install Java 17**
   ```bash
   # Ubuntu/Debian
   sudo apt update
   sudo apt install openjdk-17-jdk
   
   # CentOS/RHEL
   sudo yum install java-17-openjdk-devel
   ```

2. **Install PostgreSQL**
   ```bash
   # Ubuntu/Debian
   sudo apt install postgresql postgresql-contrib
   
   # CentOS/RHEL
   sudo yum install postgresql-server postgresql-contrib
   ```

3. **Install Redis**
   ```bash
   # Ubuntu/Debian
   sudo apt install redis-server
   
   # CentOS/RHEL
   sudo yum install redis
   ```

4. **Configure PostgreSQL**
   ```bash
   # Create database and user
   sudo -u postgres psql
   CREATE DATABASE filemanagement;
   CREATE USER filemanagement WITH PASSWORD 'secure_password';
   GRANT ALL PRIVILEGES ON DATABASE filemanagement TO filemanagement;
   \q
   ```

5. **Configure Redis**
   ```bash
   # Edit Redis configuration
   sudo nano /etc/redis/redis.conf
   
   # Set password (optional)
   requirepass your_redis_password
   
   # Start Redis
   sudo systemctl start redis
   sudo systemctl enable redis
   ```

6. **Deploy the application**
   ```bash
   # Create application directory
   sudo mkdir -p /opt/filemanagement
   sudo chown $USER:$USER /opt/filemanagement
   
   # Copy application files
   cp target/file-management-system-1.0.0.jar /opt/filemanagement/
   cp -r src/main/resources /opt/filemanagement/
   
   # Create necessary directories
   mkdir -p /opt/filemanagement/uploads
   mkdir -p /opt/filemanagement/logs
   
   # Set environment variables
   export SPRING_PROFILES_ACTIVE=prod
   export DB_USERNAME=filemanagement
   export DB_PASSWORD=secure_password
   export REDIS_HOST=localhost
   export REDIS_PORT=6379
   export JWT_SECRET=your_jwt_secret_key
   export FILE_UPLOAD_DIR=/opt/filemanagement/uploads
   
   # Run the application
   java -jar /opt/filemanagement/file-management-system-1.0.0.jar
   ```

### 3. Cloud Deployment

#### AWS Deployment

1. **Create EC2 instance**
   ```bash
   # Launch EC2 instance with Ubuntu 20.04
   # Instance type: t3.medium or larger
   # Security groups: Allow ports 22, 80, 443, 8080
   ```

2. **Install Docker**
   ```bash
   sudo apt update
   sudo apt install docker.io docker-compose
   sudo usermod -aG docker $USER
   ```

3. **Deploy application**
   ```bash
   # Clone repository
   git clone <repository-url>
   cd file-management-system
   
   # Configure for AWS
   # Update docker-compose.yml with AWS RDS and ElastiCache endpoints
   
   # Deploy
   docker-compose up -d
   ```

4. **Configure Load Balancer**
   ```bash
   # Use AWS Application Load Balancer
   # Configure SSL certificate
   # Set up health checks
   ```

#### Google Cloud Platform

1. **Create Compute Engine instance**
   ```bash
   # Use gcloud CLI
   gcloud compute instances create filemanagement \
     --image-family=ubuntu-2004-lts \
     --image-project=ubuntu-os-cloud \
     --machine-type=e2-medium \
     --zone=us-central1-a
   ```

2. **Deploy using Cloud Run**
   ```bash
   # Build and push to Container Registry
   docker build -t gcr.io/PROJECT_ID/filemanagement .
   docker push gcr.io/PROJECT_ID/filemanagement
   
   # Deploy to Cloud Run
   gcloud run deploy filemanagement \
     --image gcr.io/PROJECT_ID/filemanagement \
     --platform managed \
     --region us-central1 \
     --allow-unauthenticated
   ```

#### Azure Deployment

1. **Create Azure Container Instances**
   ```bash
   # Use Azure CLI
   az container create \
     --resource-group myResourceGroup \
     --name filemanagement \
     --image your-registry/filemanagement:latest \
     --ports 8080 \
     --environment-variables \
       SPRING_PROFILES_ACTIVE=prod \
       DB_HOST=your-db-host \
       REDIS_HOST=your-redis-host
   ```

## Configuration

### Environment Variables

| Variable | Description | Default | Required |
|----------|-------------|---------|----------|
| `SPRING_PROFILES_ACTIVE` | Active profile | `default` | No |
| `DB_USERNAME` | Database username | `filemanagement` | Yes |
| `DB_PASSWORD` | Database password | - | Yes |
| `DB_HOST` | Database host | `localhost` | Yes |
| `DB_PORT` | Database port | `5432` | No |
| `REDIS_HOST` | Redis host | `localhost` | Yes |
| `REDIS_PORT` | Redis port | `6379` | No |
| `REDIS_PASSWORD` | Redis password | - | No |
| `JWT_SECRET` | JWT secret key | - | Yes |
| `FILE_UPLOAD_DIR` | Upload directory | `./uploads` | No |

### Application Profiles

#### Development Profile (`application.yml`)
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true
```

#### Production Profile (`application-prod.yml`)
```yaml
spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:filemanagement}
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
```

## Monitoring and Logging

### Health Checks
```bash
# Application health
curl http://localhost:8080/api/actuator/health

# Database health
curl http://localhost:8080/api/actuator/health/db

# Redis health
curl http://localhost:8080/api/actuator/health/redis
```

### Logging Configuration
```yaml
logging:
  level:
    com.filemanagement: INFO
    org.springframework.security: WARN
  file:
    name: /opt/filemanagement/logs/application.log
  pattern:
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
```

### Monitoring with Prometheus
```yaml
# Add to application.yml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    prometheus:
      enabled: true
```

## Backup and Recovery

### Database Backup
```bash
# PostgreSQL backup
pg_dump -h localhost -U filemanagement -d filemanagement > backup_$(date +%Y%m%d_%H%M%S).sql

# Restore from backup
psql -h localhost -U filemanagement -d filemanagement < backup_file.sql
```

### File System Backup
```bash
# Backup uploads directory
tar -czf uploads_backup_$(date +%Y%m%d_%H%M%S).tar.gz /opt/filemanagement/uploads

# Restore uploads
tar -xzf uploads_backup_file.tar.gz -C /
```

### Automated Backup Script
```bash
#!/bin/bash
# backup.sh

BACKUP_DIR="/opt/backups"
APP_DIR="/opt/filemanagement"
DATE=$(date +%Y%m%d_%H%M%S)

# Create backup directory
mkdir -p $BACKUP_DIR

# Database backup
pg_dump -h localhost -U filemanagement -d filemanagement > $BACKUP_DIR/db_backup_$DATE.sql

# File system backup
tar -czf $BACKUP_DIR/uploads_backup_$DATE.tar.gz $APP_DIR/uploads

# Clean old backups (keep 7 days)
find $BACKUP_DIR -name "*.sql" -mtime +7 -delete
find $BACKUP_DIR -name "*.tar.gz" -mtime +7 -delete
```

## Security Considerations

### SSL/TLS Configuration
```yaml
# application-prod.yml
server:
  ssl:
    enabled: true
    key-store: /opt/filemanagement/keystore.p12
    key-store-password: your_keystore_password
    key-store-type: PKCS12
```

### Firewall Configuration
```bash
# Allow only necessary ports
sudo ufw allow 22    # SSH
sudo ufw allow 80    # HTTP
sudo ufw allow 443   # HTTPS
sudo ufw allow 8080  # Application (if not behind proxy)
sudo ufw enable
```

### Database Security
```bash
# PostgreSQL security
sudo -u postgres psql
ALTER USER filemanagement PASSWORD 'strong_password';
REVOKE ALL ON SCHEMA public FROM PUBLIC;
GRANT USAGE ON SCHEMA public TO filemanagement;
GRANT CREATE ON SCHEMA public TO filemanagement;
```

## Troubleshooting

### Common Issues

1. **Application won't start**
   ```bash
   # Check logs
   docker-compose logs app
   
   # Check environment variables
   docker-compose config
   ```

2. **Database connection issues**
   ```bash
   # Test database connection
   psql -h localhost -U filemanagement -d filemanagement
   
   # Check database status
   sudo systemctl status postgresql
   ```

3. **Redis connection issues**
   ```bash
   # Test Redis connection
   redis-cli ping
   
   # Check Redis status
   sudo systemctl status redis
   ```

4. **File upload issues**
   ```bash
   # Check disk space
   df -h
   
   # Check permissions
   ls -la /opt/filemanagement/uploads
   ```

### Performance Optimization

1. **Database Optimization**
   ```sql
   -- Create indexes
   CREATE INDEX idx_files_owner ON file_metadata(owner_id);
   CREATE INDEX idx_files_public ON file_metadata(is_public);
   CREATE INDEX idx_folders_owner ON folders(owner_id);
   ```

2. **Redis Optimization**
   ```bash
   # Configure Redis memory
   echo "maxmemory 256mb" >> /etc/redis/redis.conf
   echo "maxmemory-policy allkeys-lru" >> /etc/redis/redis.conf
   ```

3. **Application Optimization**
   ```yaml
   # JVM tuning
   JAVA_OPTS="-Xms512m -Xmx2g -XX:+UseG1GC"
   ```

## Scaling

### Horizontal Scaling
```yaml
# docker-compose.yml
services:
  app:
    deploy:
      replicas: 3
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - DB_HOST=postgres
      - REDIS_HOST=redis
```

### Load Balancer Configuration
```nginx
# nginx.conf
upstream filemanagement {
    server app1:8080;
    server app2:8080;
    server app3:8080;
}

server {
    listen 80;
    location / {
        proxy_pass http://filemanagement;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

## Maintenance

### Regular Maintenance Tasks
1. **Database cleanup**: Remove old file metadata
2. **File cleanup**: Remove orphaned files
3. **Log rotation**: Manage log file sizes
4. **Security updates**: Keep dependencies updated
5. **Backup verification**: Test backup restoration

### Update Procedure
```bash
# 1. Backup current deployment
./backup.sh

# 2. Pull latest changes
git pull origin main

# 3. Build new version
mvn clean package

# 4. Update Docker image
docker-compose build

# 5. Deploy new version
docker-compose up -d

# 6. Verify deployment
curl http://localhost:8080/api/actuator/health
```

This deployment guide provides comprehensive instructions for deploying the File Management System in various environments. Choose the deployment method that best fits your requirements and infrastructure.
