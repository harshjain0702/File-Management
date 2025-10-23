# File Management System API Documentation

## Overview

The File Management System provides a comprehensive RESTful API for file and folder management with user authentication and authorization.

## Base URL
- Development: `http://localhost:8080/api`
- Production: `https://your-domain.com/api`

## Authentication

All protected endpoints require a JWT token in the Authorization header:
```
Authorization: Bearer <jwt-token>
```

## API Endpoints

### Authentication Endpoints

#### 1. User Registration
**POST** `/auth/signup`

Register a new user account.

**Request Body:**
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

**Response:**
```json
{
  "message": "User registered successfully!"
}
```

**Error Responses:**
- `400 Bad Request`: Validation errors or user already exists
- `500 Internal Server Error`: Server error

#### 2. User Login
**POST** `/auth/signin`

Authenticate user and receive JWT token.

**Request Body:**
```json
{
  "username": "john_doe",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "roles": ["ROLE_USER"]
}
```

**Error Responses:**
- `400 Bad Request`: Invalid credentials
- `401 Unauthorized`: Authentication failed

#### 3. Get Current User
**GET** `/auth/me`

Get current authenticated user information.

**Response:**
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "isActive": true,
  "storageQuotaBytes": 1073741824,
  "usedStorageBytes": 0,
  "createdAt": "2024-01-01T00:00:00",
  "updatedAt": "2024-01-01T00:00:00"
}
```

### File Management Endpoints

#### 1. Upload File
**POST** `/files/upload`

Upload a new file to the system.

**Request:**
- Content-Type: `multipart/form-data`
- Parameters:
  - `file` (required): The file to upload
  - `folderId` (optional): ID of the folder to upload to

**Response:**
```json
{
  "id": 1,
  "fileName": "uuid-generated-name.pdf",
  "originalFileName": "document.pdf",
  "filePath": "/uploads/john_doe/uuid-generated-name.pdf",
  "fileSizeBytes": 1024000,
  "mimeType": "application/pdf",
  "fileExtension": ".pdf",
  "contentHash": "sha256hash...",
  "isPublic": false,
  "downloadCount": 0,
  "createdAt": "2024-01-01T00:00:00",
  "owner": {
    "id": 1,
    "username": "john_doe"
  }
}
```

**Error Responses:**
- `400 Bad Request`: File validation errors
- `413 Payload Too Large`: File size exceeds limit
- `507 Insufficient Storage`: Storage quota exceeded

#### 2. Download File
**GET** `/files/download/{fileId}`

Download a file by its ID.

**Response:**
- File content with appropriate Content-Type and Content-Disposition headers

**Error Responses:**
- `404 Not Found`: File not found
- `403 Forbidden`: Access denied (private file)

#### 3. Get User Files
**GET** `/files/my-files`

Get paginated list of user's files.

**Query Parameters:**
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 20)
- `sort` (optional): Sort field and direction (e.g., `createdAt,desc`)

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "fileName": "document.pdf",
      "originalFileName": "document.pdf",
      "fileSizeBytes": 1024000,
      "mimeType": "application/pdf",
      "isPublic": false,
      "downloadCount": 5,
      "createdAt": "2024-01-01T00:00:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20
  },
  "totalElements": 1,
  "totalPages": 1
}
```

#### 4. Search Files
**GET** `/files/search`

Search files by name.

**Query Parameters:**
- `fileName` (required): Search term

**Response:**
```json
[
  {
    "id": 1,
    "fileName": "document.pdf",
    "originalFileName": "document.pdf",
    "fileSizeBytes": 1024000,
    "mimeType": "application/pdf",
    "createdAt": "2024-01-01T00:00:00"
  }
]
```

#### 5. Get Files by Extension
**GET** `/files/by-extension`

Get files filtered by extension.

**Query Parameters:**
- `extension` (required): File extension (e.g., `.pdf`, `.jpg`)

**Response:**
```json
[
  {
    "id": 1,
    "fileName": "document.pdf",
    "originalFileName": "document.pdf",
    "fileSizeBytes": 1024000,
    "mimeType": "application/pdf",
    "createdAt": "2024-01-01T00:00:00"
  }
]
```

#### 6. Update File
**PUT** `/files/{fileId}`

Update file metadata.

**Query Parameters:**
- `newName` (optional): New display name
- `isPublic` (optional): Make file public/private

**Response:**
```json
{
  "id": 1,
  "fileName": "document.pdf",
  "originalFileName": "Updated Name.pdf",
  "isPublic": true,
  "updatedAt": "2024-01-01T00:00:00"
}
```

#### 7. Delete File
**DELETE** `/files/{fileId}`

Delete a file permanently.

**Response:**
```json
{
  "message": "File deleted successfully"
}
```

**Error Responses:**
- `404 Not Found`: File not found
- `403 Forbidden`: Access denied

#### 8. Get Public Files
**GET** `/files/public`

Get publicly accessible files.

**Query Parameters:**
- `page` (optional): Page number
- `size` (optional): Page size

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "fileName": "public-document.pdf",
      "originalFileName": "public-document.pdf",
      "fileSizeBytes": 1024000,
      "mimeType": "application/pdf",
      "isPublic": true,
      "downloadCount": 10,
      "createdAt": "2024-01-01T00:00:00"
    }
  ],
  "totalElements": 1,
  "totalPages": 1
}
```

#### 9. Get Popular Files
**GET** `/files/popular`

Get most downloaded files.

**Query Parameters:**
- `page` (optional): Page number
- `size` (optional): Page size

**Response:**
```json
[
  {
    "id": 1,
    "fileName": "popular-document.pdf",
    "originalFileName": "popular-document.pdf",
    "fileSizeBytes": 1024000,
    "mimeType": "application/pdf",
    "isPublic": true,
    "downloadCount": 100,
    "createdAt": "2024-01-01T00:00:00"
  }
]
```

### Folder Management Endpoints

#### 1. Create Folder
**POST** `/folders`

Create a new folder.

**Request:**
- Content-Type: `application/x-www-form-urlencoded`
- Parameters:
  - `name` (required): Folder name
  - `description` (optional): Folder description
  - `parentFolderId` (optional): Parent folder ID

**Response:**
```json
{
  "id": 1,
  "name": "My Documents",
  "description": "Personal documents",
  "path": "/john_doe/My Documents",
  "isPublic": false,
  "createdAt": "2024-01-01T00:00:00",
  "owner": {
    "id": 1,
    "username": "john_doe"
  }
}
```

#### 2. Get User Folders
**GET** `/folders`

Get all folders owned by the current user.

**Response:**
```json
[
  {
    "id": 1,
    "name": "My Documents",
    "description": "Personal documents",
    "path": "/john_doe/My Documents",
    "isPublic": false,
    "createdAt": "2024-01-01T00:00:00"
  }
]
```

#### 3. Get Root Folders
**GET** `/folders/root`

Get root-level folders (no parent).

**Response:**
```json
[
  {
    "id": 1,
    "name": "My Documents",
    "description": "Personal documents",
    "path": "/john_doe/My Documents",
    "isPublic": false,
    "createdAt": "2024-01-01T00:00:00"
  }
]
```

#### 4. Get Subfolders
**GET** `/folders/{folderId}/subfolders`

Get subfolders of a specific folder.

**Response:**
```json
[
  {
    "id": 2,
    "name": "Work Documents",
    "description": "Work-related files",
    "path": "/john_doe/My Documents/Work Documents",
    "isPublic": false,
    "createdAt": "2024-01-01T00:00:00"
  }
]
```

#### 5. Get Folder
**GET** `/folders/{folderId}`

Get folder details by ID.

**Response:**
```json
{
  "id": 1,
  "name": "My Documents",
  "description": "Personal documents",
  "path": "/john_doe/My Documents",
  "isPublic": false,
  "createdAt": "2024-01-01T00:00:00",
  "owner": {
    "id": 1,
    "username": "john_doe"
  }
}
```

#### 6. Search Folders
**GET** `/folders/search`

Search folders by name.

**Query Parameters:**
- `name` (required): Search term

**Response:**
```json
[
  {
    "id": 1,
    "name": "My Documents",
    "description": "Personal documents",
    "path": "/john_doe/My Documents",
    "isPublic": false,
    "createdAt": "2024-01-01T00:00:00"
  }
]
```

#### 7. Update Folder
**PUT** `/folders/{folderId}`

Update folder metadata.

**Query Parameters:**
- `name` (optional): New folder name
- `description` (optional): New description
- `isPublic` (optional): Make folder public/private

**Response:**
```json
{
  "id": 1,
  "name": "Updated Documents",
  "description": "Updated description",
  "isPublic": true,
  "updatedAt": "2024-01-01T00:00:00"
}
```

#### 8. Delete Folder
**DELETE** `/folders/{folderId}`

Delete a folder (must be empty).

**Response:**
```json
{
  "message": "Folder deleted successfully"
}
```

**Error Responses:**
- `400 Bad Request`: Folder contains files or subfolders
- `404 Not Found`: Folder not found
- `403 Forbidden`: Access denied

#### 9. Get Public Folders
**GET** `/folders/public`

Get publicly accessible folders.

**Response:**
```json
[
  {
    "id": 1,
    "name": "Public Documents",
    "description": "Shared documents",
    "path": "/john_doe/Public Documents",
    "isPublic": true,
    "createdAt": "2024-01-01T00:00:00"
  }
]
```

## Error Handling

### Standard Error Response Format
```json
{
  "error": "Error type",
  "message": "Detailed error message"
}
```

### HTTP Status Codes

| Code | Description |
|------|-------------|
| 200 | OK - Request successful |
| 201 | Created - Resource created |
| 400 | Bad Request - Invalid request data |
| 401 | Unauthorized - Authentication required |
| 403 | Forbidden - Access denied |
| 404 | Not Found - Resource not found |
| 413 | Payload Too Large - File size exceeded |
| 500 | Internal Server Error - Server error |

### Validation Errors
```json
{
  "username": "Username is required",
  "email": "Email format is invalid",
  "password": "Password must be at least 6 characters"
}
```

## Rate Limiting

- File uploads: 10 requests per minute per user
- API calls: 100 requests per minute per user
- Download requests: 50 requests per minute per user

## File Size Limits

- Maximum file size: 100MB (development), 500MB (production)
- Maximum request size: 100MB (development), 500MB (production)
- Storage quota per user: 1GB (default), configurable

## Supported File Types

The system supports all file types. Common MIME types include:
- Documents: `application/pdf`, `application/msword`, `application/vnd.openxmlformats-officedocument.wordprocessingml.document`
- Images: `image/jpeg`, `image/png`, `image/gif`
- Archives: `application/zip`, `application/x-rar-compressed`
- Videos: `video/mp4`, `video/avi`
- Audio: `audio/mpeg`, `audio/wav`

## Caching

- User data: Cached for 60 minutes
- File metadata: Cached for 30 minutes
- Folder structure: Cached for 15 minutes
- Public files: Cached for 5 minutes

## Security Considerations

1. **Authentication**: All protected endpoints require valid JWT token
2. **Authorization**: Users can only access their own files and folders
3. **File Validation**: Files are validated for type and size
4. **Path Traversal**: Protection against directory traversal attacks
5. **Content Security**: File content is scanned for malicious patterns
6. **Rate Limiting**: Protection against abuse and DoS attacks

## Examples

### Complete File Upload Flow

1. **Register User**
```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"password123","firstName":"Test","lastName":"User"}'
```

2. **Login**
```bash
curl -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'
```

3. **Create Folder**
```bash
curl -X POST http://localhost:8080/api/folders \
  -H "Authorization: Bearer <jwt-token>" \
  -d "name=My Documents&description=Personal files"
```

4. **Upload File**
```bash
curl -X POST http://localhost:8080/api/files/upload \
  -H "Authorization: Bearer <jwt-token>" \
  -F "file=@document.pdf" \
  -F "folderId=1"
```

5. **Download File**
```bash
curl -X GET http://localhost:8080/api/files/download/1 \
  -H "Authorization: Bearer <jwt-token>" \
  -o downloaded_file.pdf
```
