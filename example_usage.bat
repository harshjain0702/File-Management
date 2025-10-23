@echo off
REM File Management System - Complete Usage Example for Windows
REM This script demonstrates how to use all the API endpoints

set BASE_URL=http://localhost:8080/api

echo 🚀 File Management System - Usage Example
echo ==========================================

REM Step 1: Register a new user
echo 📝 Step 1: Registering a new user...
curl -s -X POST %BASE_URL%/auth/signup -H "Content-Type: application/json" -d "{\"username\": \"demo_user\", \"email\": \"demo@example.com\", \"password\": \"password123\", \"firstName\": \"Demo\", \"lastName\": \"User\"}"

echo.
echo.

REM Step 2: Login and get JWT token
echo 🔐 Step 2: Logging in...
curl -s -X POST %BASE_URL%/auth/signin -H "Content-Type: application/json" -d "{\"username\": \"demo_user\", \"password\": \"password123\"}"

echo.
echo.

REM Note: In a real scenario, you would parse the JWT token from the response
set JWT_TOKEN=eyJhbGciOiJIUzUxMiJ9...

echo 🔑 JWT Token: %JWT_TOKEN%
echo.

REM Step 3: Get current user info
echo 👤 Step 3: Getting current user info...
curl -s -X GET %BASE_URL%/auth/me -H "Authorization: Bearer %JWT_TOKEN%"

echo.
echo.

REM Step 4: Create a folder
echo 📁 Step 4: Creating a folder...
curl -s -X POST %BASE_URL%/folders -H "Authorization: Bearer %JWT_TOKEN%" -d "name=My Documents&description=Personal files"

echo.
echo.

REM Step 5: Get user folders
echo 📂 Step 5: Getting user folders...
curl -s -X GET %BASE_URL%/folders -H "Authorization: Bearer %JWT_TOKEN%"

echo.
echo.

REM Step 6: Create a test file and upload
echo 📤 Step 6: Creating a test file and uploading...
echo This is a test document content. > test_document.txt

curl -s -X POST %BASE_URL%/files/upload -H "Authorization: Bearer %JWT_TOKEN%" -F "file=@test_document.txt" -F "folderId=1"

echo.
echo.

REM Step 7: Get user files
echo 📋 Step 7: Getting user files...
curl -s -X GET %BASE_URL%/files/my-files -H "Authorization: Bearer %JWT_TOKEN%"

echo.
echo.

REM Step 8: Search files
echo 🔍 Step 8: Searching files...
curl -s -X GET "%BASE_URL%/files/search?fileName=test" -H "Authorization: Bearer %JWT_TOKEN%"

echo.
echo.

REM Step 9: Get files by extension
echo 📄 Step 9: Getting files by extension...
curl -s -X GET "%BASE_URL%/files/by-extension?extension=.txt" -H "Authorization: Bearer %JWT_TOKEN%"

echo.
echo.

REM Step 10: Download a file
echo ⬇️ Step 10: Downloading a file...
curl -s -X GET %BASE_URL%/files/download/1 -H "Authorization: Bearer %JWT_TOKEN%" -o downloaded_file.txt

echo File downloaded as downloaded_file.txt
echo.

REM Step 11: Update file metadata
echo ✏️ Step 11: Updating file metadata...
curl -s -X PUT %BASE_URL%/files/1 -H "Authorization: Bearer %JWT_TOKEN%" -d "newName=Updated Document&isPublic=true"

echo.
echo.

REM Step 12: Get public files
echo 🌐 Step 12: Getting public files...
curl -s -X GET %BASE_URL%/files/public -H "Authorization: Bearer %JWT_TOKEN%"

echo.
echo.

REM Step 13: Get popular files
echo 🔥 Step 13: Getting popular files...
curl -s -X GET %BASE_URL%/files/popular -H "Authorization: Bearer %JWT_TOKEN%"

echo.
echo.

REM Step 14: Delete a file
echo 🗑️ Step 14: Deleting a file...
curl -s -X DELETE %BASE_URL%/files/1 -H "Authorization: Bearer %JWT_TOKEN%"

echo.
echo.

REM Step 15: Clean up
echo 🧹 Step 15: Cleaning up...
del test_document.txt downloaded_file.txt 2>nul

echo ✅ Example completed!
echo.
echo 📚 For more detailed API documentation, see API_DOCUMENTATION.md
echo 🚀 For deployment instructions, see DEPLOYMENT_GUIDE.md

pause
