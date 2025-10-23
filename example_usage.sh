#!/bin/bash

# File Management System - Complete Usage Example
# This script demonstrates how to use all the API endpoints

BASE_URL="http://localhost:8080/api"

echo "🚀 File Management System - Usage Example"
echo "=========================================="

# Step 1: Register a new user
echo "📝 Step 1: Registering a new user..."
REGISTER_RESPONSE=$(curl -s -X POST $BASE_URL/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "demo_user",
    "email": "demo@example.com",
    "password": "password123",
    "firstName": "Demo",
    "lastName": "User"
  }')

echo "Registration response: $REGISTER_RESPONSE"
echo ""

# Step 2: Login and get JWT token
echo "🔐 Step 2: Logging in..."
LOGIN_RESPONSE=$(curl -s -X POST $BASE_URL/auth/signin \
  -H "Content-Type: application/json" \
  -d '{
    "username": "demo_user",
    "password": "password123"
  }')

echo "Login response: $LOGIN_RESPONSE"
echo ""

# Extract JWT token (you'll need to parse this in a real scenario)
JWT_TOKEN="eyJhbGciOiJIUzUxMiJ9..." # Replace with actual token from login response

echo "🔑 JWT Token: $JWT_TOKEN"
echo ""

# Step 3: Get current user info
echo "👤 Step 3: Getting current user info..."
curl -s -X GET $BASE_URL/auth/me \
  -H "Authorization: Bearer $JWT_TOKEN" | jq .
echo ""

# Step 4: Create a folder
echo "📁 Step 4: Creating a folder..."
FOLDER_RESPONSE=$(curl -s -X POST $BASE_URL/folders \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d "name=My Documents&description=Personal files")

echo "Folder creation response: $FOLDER_RESPONSE"
echo ""

# Step 5: Get user folders
echo "📂 Step 5: Getting user folders..."
curl -s -X GET $BASE_URL/folders \
  -H "Authorization: Bearer $JWT_TOKEN" | jq .
echo ""

# Step 6: Upload a file (create a test file first)
echo "📤 Step 6: Creating a test file and uploading..."
echo "This is a test document content." > test_document.txt

UPLOAD_RESPONSE=$(curl -s -X POST $BASE_URL/files/upload \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -F "file=@test_document.txt" \
  -F "folderId=1")

echo "Upload response: $UPLOAD_RESPONSE"
echo ""

# Step 7: Get user files
echo "📋 Step 7: Getting user files..."
curl -s -X GET $BASE_URL/files/my-files \
  -H "Authorization: Bearer $JWT_TOKEN" | jq .
echo ""

# Step 8: Search files
echo "🔍 Step 8: Searching files..."
curl -s -X GET "$BASE_URL/files/search?fileName=test" \
  -H "Authorization: Bearer $JWT_TOKEN" | jq .
echo ""

# Step 9: Get files by extension
echo "📄 Step 9: Getting files by extension..."
curl -s -X GET "$BASE_URL/files/by-extension?extension=.txt" \
  -H "Authorization: Bearer $JWT_TOKEN" | jq .
echo ""

# Step 10: Download a file
echo "⬇️ Step 10: Downloading a file..."
curl -s -X GET $BASE_URL/files/download/1 \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -o downloaded_file.txt

echo "File downloaded as downloaded_file.txt"
echo ""

# Step 11: Update file metadata
echo "✏️ Step 11: Updating file metadata..."
curl -s -X PUT $BASE_URL/files/1 \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d "newName=Updated Document&isPublic=true" | jq .
echo ""

# Step 12: Get public files
echo "🌐 Step 12: Getting public files..."
curl -s -X GET $BASE_URL/files/public \
  -H "Authorization: Bearer $JWT_TOKEN" | jq .
echo ""

# Step 13: Get popular files
echo "🔥 Step 13: Getting popular files..."
curl -s -X GET $BASE_URL/files/popular \
  -H "Authorization: Bearer $JWT_TOKEN" | jq .
echo ""

# Step 14: Delete a file
echo "🗑️ Step 14: Deleting a file..."
curl -s -X DELETE $BASE_URL/files/1 \
  -H "Authorization: Bearer $JWT_TOKEN"
echo ""

# Step 15: Delete the test file
echo "🧹 Step 15: Cleaning up..."
rm -f test_document.txt downloaded_file.txt

echo "✅ Example completed!"
echo ""
echo "📚 For more detailed API documentation, see API_DOCUMENTATION.md"
echo "🚀 For deployment instructions, see DEPLOYMENT_GUIDE.md"
