# File Management System - Complete Usage Guide

## 🚀 Quick Start

### **Step 1: Start the Application**

**Option A: Using Docker Compose (Recommended)**
```bash
docker-compose up -d
```

**Option B: Manual Setup**
```bash
# Start PostgreSQL
docker run -d --name postgres \
  -e POSTGRES_DB=filemanagement \
  -e POSTGRES_USER=filemanagement \
  -e POSTGRES_PASSWORD=password \
  -p 5432:5432 \
  postgres:15-alpine

# Start Redis
docker run -d --name redis \
  -p 6379:6379 \
  redis:7-alpine

# Build and run
mvn clean package
java -jar target/file-management-system-1.0.0.jar
```

### **Step 2: Verify the Application is Running**

- **API**: http://localhost:8080/api
- **H2 Console**: http://localhost:8080/api/h2-console
- **Health Check**: http://localhost:8080/api/actuator/health

## 🔐 Authentication

### **Default Admin Account**
- **Username**: `admin`
- **Password**: `admin123`

### **Register a New User**
```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "your_username",
    "email": "your_email@example.com",
    "password": "your_password",
    "firstName": "Your",
    "lastName": "Name"
  }'
```

### **Login and Get JWT Token**
```bash
curl -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{
    "username": "your_username",
    "password": "your_password"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "your_username",
  "email": "your_email@example.com",
  "roles": ["ROLE_USER"]
}
```

## 📁 File Management

### **1. Create a Folder**
```bash
curl -X POST http://localhost:8080/api/folders \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d "name=My Documents&description=Personal files"
```

### **2. Upload a File**
```bash
curl -X POST http://localhost:8080/api/files/upload \
  -H "Authorization: Bearer <your-jwt-token>" \
  -F "file=@/path/to/your/file.pdf" \
  -F "folderId=1"
```

### **3. Get Your Files**
```bash
curl -X GET http://localhost:8080/api/files/my-files \
  -H "Authorization: Bearer <your-jwt-token>"
```

### **4. Download a File**
```bash
curl -X GET http://localhost:8080/api/files/download/1 \
  -H "Authorization: Bearer <your-jwt-token>" \
  -o downloaded_file.pdf
```

### **5. Search Files**
```bash
curl -X GET "http://localhost:8080/api/files/search?fileName=document" \
  -H "Authorization: Bearer <your-jwt-token>"
```

### **6. Delete a File**
```bash
curl -X DELETE http://localhost:8080/api/files/1 \
  -H "Authorization: Bearer <your-jwt-token>"
```

## 📂 Folder Management

### **1. Get Your Folders**
```bash
curl -X GET http://localhost:8080/api/folders \
  -H "Authorization: Bearer <your-jwt-token>"
```

### **2. Get Root Folders**
```bash
curl -X GET http://localhost:8080/api/folders/root \
  -H "Authorization: Bearer <your-jwt-token>"
```

### **3. Get Subfolders**
```bash
curl -X GET http://localhost:8080/api/folders/1/subfolders \
  -H "Authorization: Bearer <your-jwt-token>"
```

### **4. Update Folder**
```bash
curl -X PUT http://localhost:8080/api/folders/1 \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d "name=Updated Folder&description=New description&isPublic=true"
```

### **5. Delete Folder**
```bash
curl -X DELETE http://localhost:8080/api/folders/1 \
  -H "Authorization: Bearer <your-jwt-token>"
```

## 🔍 Advanced Features

### **Search and Filter**

**Search Files by Name:**
```bash
curl -X GET "http://localhost:8080/api/files/search?fileName=document" \
  -H "Authorization: Bearer <your-jwt-token>"
```

**Get Files by Extension:**
```bash
curl -X GET "http://localhost:8080/api/files/by-extension?extension=.pdf" \
  -H "Authorization: Bearer <your-jwt-token>"
```

**Get Public Files:**
```bash
curl -X GET http://localhost:8080/api/files/public \
  -H "Authorization: Bearer <your-jwt-token>"
```

**Get Popular Files:**
```bash
curl -X GET http://localhost:8080/api/files/popular \
  -H "Authorization: Bearer <your-jwt-token>"
```

### **File Metadata Management**

**Update File Metadata:**
```bash
curl -X PUT http://localhost:8080/api/files/1 \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d "newName=New File Name&isPublic=true"
```

## 🛠️ Using with Different Tools

### **Postman Collection**

1. **Import the API endpoints into Postman**
2. **Set up environment variables:**
   - `base_url`: `http://localhost:8080/api`
   - `jwt_token`: Your JWT token

3. **Create a pre-request script to automatically add the JWT token:**
```javascript
pm.request.headers.add({
    key: 'Authorization',
    value: 'Bearer ' + pm.environment.get('jwt_token')
});
```

### **Using with JavaScript/Fetch**

```javascript
const baseUrl = 'http://localhost:8080/api';
const jwtToken = 'your-jwt-token-here';

// Upload a file
const uploadFile = async (file, folderId = null) => {
    const formData = new FormData();
    formData.append('file', file);
    if (folderId) formData.append('folderId', folderId);
    
    const response = await fetch(`${baseUrl}/files/upload`, {
        method: 'POST',
        headers: {
            'Authorization': `Bearer ${jwtToken}`
        },
        body: formData
    });
    
    return response.json();
};

// Get user files
const getUserFiles = async () => {
    const response = await fetch(`${baseUrl}/files/my-files`, {
        headers: {
            'Authorization': `Bearer ${jwtToken}`
        }
    });
    
    return response.json();
};
```

### **Using with Python/Requests**

```python
import requests

base_url = 'http://localhost:8080/api'
jwt_token = 'your-jwt-token-here'
headers = {'Authorization': f'Bearer {jwt_token}'}

# Upload a file
def upload_file(file_path, folder_id=None):
    with open(file_path, 'rb') as f:
        files = {'file': f}
        data = {'folderId': folder_id} if folder_id else {}
        response = requests.post(f'{base_url}/files/upload', 
                               headers=headers, files=files, data=data)
    return response.json()

# Get user files
def get_user_files():
    response = requests.get(f'{base_url}/files/my-files', headers=headers)
    return response.json()
```

## 📊 Monitoring and Health Checks

### **Application Health**
```bash
curl http://localhost:8080/api/actuator/health
```

### **Database Health**
```bash
curl http://localhost:8080/api/actuator/health/db
```

### **Redis Health**
```bash
curl http://localhost:8080/api/actuator/health/redis
```

### **Application Info**
```bash
curl http://localhost:8080/api/actuator/info
```

## 🐛 Troubleshooting

### **Common Issues**

1. **"Connection refused" error:**
   - Make sure the application is running
   - Check if port 8080 is available
   - Verify Docker containers are running

2. **"Unauthorized" error:**
   - Check if your JWT token is valid
   - Make sure you're including the "Bearer " prefix
   - Try logging in again to get a fresh token

3. **"File not found" error:**
   - Check if the file ID exists
   - Verify you have permission to access the file

4. **"Storage quota exceeded" error:**
   - Delete some files to free up space
   - Contact admin to increase your storage quota

### **Debug Mode**

Enable debug logging by setting the log level in `application.yml`:
```yaml
logging:
  level:
    com.filemanagement: DEBUG
```

### **Check Application Logs**

**Docker Compose:**
```bash
docker-compose logs app
```

**Manual setup:**
```bash
tail -f logs/application.log
```

## 🎯 Complete Example Workflow

### **1. Start the Application**
```bash
docker-compose up -d
```

### **2. Register and Login**
```bash
# Register
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"password123","firstName":"Test","lastName":"User"}'

# Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}' | jq -r '.token')
```

### **3. Create Folder and Upload File**
```bash
# Create folder
curl -X POST http://localhost:8080/api/folders \
  -H "Authorization: Bearer $TOKEN" \
  -d "name=My Documents&description=Personal files"

# Create test file
echo "This is a test document" > test.txt

# Upload file
curl -X POST http://localhost:8080/api/files/upload \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@test.txt" \
  -F "folderId=1"
```

### **4. Manage Files**
```bash
# List files
curl -X GET http://localhost:8080/api/files/my-files \
  -H "Authorization: Bearer $TOKEN"

# Search files
curl -X GET "http://localhost:8080/api/files/search?fileName=test" \
  -H "Authorization: Bearer $TOKEN"

# Download file
curl -X GET http://localhost:8080/api/files/download/1 \
  -H "Authorization: Bearer $TOKEN" \
  -o downloaded_file.txt
```

## 📚 Additional Resources

- **API Documentation**: See `API_DOCUMENTATION.md` for complete API reference
- **Deployment Guide**: See `DEPLOYMENT_GUIDE.md` for production deployment
- **Example Scripts**: Run `example_usage.sh` (Linux/Mac) or `example_usage.bat` (Windows)

## 🆘 Getting Help

1. **Check the logs** for error messages
2. **Verify your JWT token** is valid and not expired
3. **Ensure all services** (PostgreSQL, Redis) are running
4. **Check the API documentation** for endpoint details
5. **Review the troubleshooting section** above

Happy file managing! 🎉
