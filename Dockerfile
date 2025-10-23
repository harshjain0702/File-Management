# Use OpenJDK 17 as base image
FROM openjdk:17-jdk-slim

# Set working directory
WORKDIR /app

# Copy Maven wrapper and pom.xml
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Make Maven wrapper executable
RUN chmod +x ./mvnw

# Download dependencies
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN ./mvnw clean package -DskipTests

# Create uploads directory
RUN mkdir -p /app/uploads

# Create logs directory
RUN mkdir -p /app/logs

# Expose port
EXPOSE 8080

# Set environment variables
ENV SPRING_PROFILES_ACTIVE=prod
ENV DB_USERNAME=filemanagement
ENV DB_PASSWORD=password
ENV REDIS_HOST=redis
ENV REDIS_PORT=6379
ENV JWT_SECRET=mySecretKey
ENV FILE_UPLOAD_DIR=/app/uploads

# Run the application
CMD ["java", "-jar", "target/file-management-system-1.0.0.jar"]
