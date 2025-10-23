# File Management System

A **complete full-stack file management system** built with Spring Boot backend and modern frontend, featuring user authentication, file upload/download, folder organization, caching, and role-based access control.

## 🎉 **Complete Application**
- **✅ Backend**: Spring Boot REST APIs with JWT authentication
- **✅ Frontend**: Modern, responsive web interface
- **✅ Database**: PostgreSQL with JPA/Hibernate
- **✅ Caching**: Redis integration
- **✅ Security**: Role-based access control
- **✅ Deployment**: Docker & Docker Compose ready

## 🚀 Features

### Core Functionality
- **User Authentication & Authorization**: JWT-based authentication with role-based access control
- **File Management**: Upload, download, delete, and organize files
- **Folder Organization**: Create, manage, and organize files in folders
- **File Metadata**: Automatic extraction of file information (MIME type, size, hash)
- **Storage Management**: User storage quotas and usage tracking

### Technical Features
- **Database Management**: JPA/Hibernate with PostgreSQL and H2 support
- **Caching**: Redis integration for improved performance
- **File Processing**: Apache Tika for metadata extraction
- **Security**: Spring Security with JWT tokens
- **API Documentation**: RESTful APIs with comprehensive error handling
- **Deployment**: Docker and Docker Compose support

### Advanced Features
- **Content Deduplication**: File hash-based duplicate detection
- **Public/Private Files**: Control file visibility
- **Download Tracking**: Monitor file download statistics
- **Search Functionality**: Find files by name, extension, or content
- **Storage Quotas**: Per-user storage limits
- **File Type Detection**: Automatic MIME type detection

## 🏗️ Architecture

### Design Patterns
- **Repository Pattern**: Data access abstraction
- **Service Layer**: Business logic encapsulation
- **DTO Pattern**: Data transfer objects for API communication
- **Dependency Injection**: Spring's IoC container
- **Aspect-Oriented Programming**: Caching and security aspects

### Technology Stack
- **Backend**: Spring Boot 3.2.0, Java 17
- **Database**: PostgreSQL (production), H2 (development)
- **Cache**: Redis
- **Security**: Spring Security, JWT
- **File Processing**: Apache Tika
- **Build Tool**: Maven
- **Containerization**: Docker, Docker Compose

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- PostgreSQL 12 or higher (for production)
- Redis 6 or higher
- Docker and Docker Compose (optional)

## 🚀 Quick Start

### Option 1: Using Docker Compose (Recommended)

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd file-management-system
   ```

2. **Start the application with Docker Compose**
   ```bash
   docker-compose up -d
   ```

3. **Access the application**
   - **🌐 Frontend**: http://localhost:8080 (Web Interface)
   - **🔌 API**: http://localhost:8080/api (REST APIs)
   - **🗄️ H2 Console**: http://localhost:8080/api/h2-console (Database)

### Option 2: Local Development

1. **Start required services**
   ```bash
   # Start PostgreSQL
   docker run -d --name postgres -e POSTGRES_DB=filemanagement -e POSTGRES_USER=filemanagement -e POSTGRES_PASSWORD=password -p 5432:5432 postgres:15-alpine
   
   # Start Redis
   docker run -d --name redis -p 6379:6379 redis:7-alpine
   ```

2. **Build and run the application**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

## 🔧 Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_USERNAME` | Database username | `filemanagement` |
| `DB_PASSWORD` | Database password | `password` |
| `REDIS_HOST` | Redis host | `localhost` |
| `REDIS_PORT` | Redis port | `6379` |
| `JWT_SECRET` | JWT secret key | `mySecretKey` |
| `FILE_UPLOAD_DIR` | File upload directory | `./uploads` |

### Application Profiles

- **Development**: `application.yml` (H2 database, debug logging)
- **Production**: `application-prod.yml` (PostgreSQL, optimized logging)

## 📚 API Documentation

### Authentication Endpoints

#### Register User
```http
POST /api/auth/signup
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

#### Login
```http
POST /api/auth/signin
Content-Type: application/json

{
  "username": "john_doe",
  "password": "password123"
}
```

#### Get Current User
```http
GET /api/auth/me
Authorization: Bearer <jwt-token>
```

### File Management Endpoints

#### Upload File
```http
POST /api/files/upload
Authorization: Bearer <jwt-token>
Content-Type: multipart/form-data

file: <file>
folderId: <optional-folder-id>
```

#### Download File
```http
GET /api/files/download/{fileId}
Authorization: Bearer <jwt-token>
```

#### Get User Files
```http
GET /api/files/my-files?page=0&size=10
Authorization: Bearer <jwt-token>
```

#### Search Files
```http
GET /api/files/search?fileName=document
Authorization: Bearer <jwt-token>
```

#### Delete File
```http
DELETE /api/files/{fileId}
Authorization: Bearer <jwt-token>
```

### Folder Management Endpoints

#### Create Folder
```http
POST /api/folders
Authorization: Bearer <jwt-token>
Content-Type: application/x-www-form-urlencoded

name=My Folder&description=Description&parentFolderId=<optional>
```

#### Get User Folders
```http
GET /api/folders
Authorization: Bearer <jwt-token>
```

#### Get Root Folders
```http
GET /api/folders/root
Authorization: Bearer <jwt-token>
```

## 🗄️ Database Schema

### Users Table
- `id`: Primary key
- `username`: Unique username
- `email`: Unique email
- `password`: Encrypted password
- `first_name`, `last_name`: User names
- `is_active`: Account status
- `storage_quota_bytes`: Storage limit
- `used_storage_bytes`: Current usage
- `created_at`, `updated_at`: Timestamps

### Files Table
- `id`: Primary key
- `file_name`: Stored filename
- `original_file_name`: Original filename
- `file_path`: Physical file path
- `file_size_bytes`: File size
- `mime_type`: MIME type
- `file_extension`: File extension
- `content_hash`: SHA-256 hash
- `is_public`: Visibility
- `download_count`: Download statistics
- `owner_id`: User reference
- `folder_id`: Folder reference

### Folders Table
- `id`: Primary key
- `name`: Folder name
- `description`: Folder description
- `path`: Folder path
- `is_public`: Visibility
- `owner_id`: User reference
- `parent_folder_id`: Parent folder reference

## 🔒 Security Features

### Authentication
- JWT-based stateless authentication
- Password encryption using BCrypt
- Token expiration and refresh

### Authorization
- Role-based access control (RBAC)
- Resource ownership validation
- Public/private file access control

### Security Headers
- CORS configuration
- CSRF protection
- XSS prevention

## 🚀 Deployment

### Docker Deployment

1. **Build the image**
   ```bash
   docker build -t file-management-system .
   ```

2. **Run with Docker Compose**
   ```bash
   docker-compose up -d
   ```

### Production Deployment

1. **Set environment variables**
   ```bash
   export DB_USERNAME=your_db_user
   export DB_PASSWORD=your_db_password
   export JWT_SECRET=your_jwt_secret
   export REDIS_HOST=your_redis_host
   ```

2. **Run the application**
   ```bash
   java -jar target/file-management-system-1.0.0.jar --spring.profiles.active=prod
   ```

## 🧪 Testing

### Unit Tests
```bash
mvn test
```

### Integration Tests
```bash
mvn verify
```

### API Testing
Use tools like Postman or curl to test the API endpoints.

## 📊 Monitoring

### Health Checks
- Application health: `/api/actuator/health`
- Database connectivity
- Redis connectivity
- File system access

### Metrics
- Request/response times
- File upload/download statistics
- User activity metrics
- Storage usage metrics

## 🔧 Development

### Code Structure
```
src/main/java/com/filemanagement/
├── config/          # Configuration classes
├── controller/      # REST controllers
├── entity/          # JPA entities
├── exception/       # Exception handling
├── payload/         # DTOs
├── repository/      # Data repositories
├── security/        # Security configuration
└── service/         # Business logic
```

### Adding New Features

1. **Create Entity**: Define JPA entity
2. **Create Repository**: Extend JpaRepository
3. **Create Service**: Implement business logic
4. **Create Controller**: Expose REST endpoints
5. **Add Tests**: Unit and integration tests

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License.

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Check the documentation
- Review the API endpoints

## 🔮 Future Enhancements

- [ ] File versioning
- [ ] File sharing with expiration
- [ ] Advanced search with full-text indexing
- [ ] File preview generation
- [ ] Cloud storage integration (AWS S3, Google Drive)
- [ ] Mobile app support
- [ ] Real-time notifications
- [ ] Advanced analytics and reporting
