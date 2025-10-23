// File Management System - Frontend JavaScript
class FileManager {
    constructor() {
        this.baseUrl = '/api';
        this.token = localStorage.getItem('jwt_token');
        this.currentUser = null;
        this.files = [];
        this.folders = [];
        
        this.init();
    }

    init() {
        this.checkAuth();
        this.setupEventListeners();
    }

    checkAuth() {
        if (this.token) {
            this.verifyToken();
        } else {
            this.showAuthSection();
        }
    }

    async verifyToken() {
        try {
            const response = await this.apiCall('/auth/me', 'GET');
            if (response.ok) {
                this.currentUser = await response.json();
                this.showMainApp();
                this.loadDashboard();
            } else {
                this.logout();
            }
        } catch (error) {
            console.error('Token verification failed:', error);
            this.logout();
        }
    }

    showAuthSection() {
        document.getElementById('authSection').style.display = 'flex';
        document.getElementById('mainApp').style.display = 'none';
    }

    showMainApp() {
        document.getElementById('authSection').style.display = 'none';
        document.getElementById('mainApp').style.display = 'block';
        document.getElementById('userName').textContent = this.currentUser.username;
        document.getElementById('navUser').style.display = 'flex';
    }

    // Authentication Methods
    async login(event) {
        event.preventDefault();
        this.showLoading();

        const username = document.getElementById('loginUsername').value;
        const password = document.getElementById('loginPassword').value;

        try {
            const response = await fetch(`${this.baseUrl}/auth/signin`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ username, password })
            });

            const data = await response.json();

            if (response.ok) {
                this.token = data.token;
                localStorage.setItem('jwt_token', this.token);
                this.currentUser = {
                    id: data.id,
                    username: data.username,
                    email: data.email
                };
                this.showMainApp();
                this.loadDashboard();
                this.showToast('Login successful!', 'success');
            } else {
                this.showToast(data.message || 'Login failed', 'error');
            }
        } catch (error) {
            this.showToast('Network error. Please try again.', 'error');
        } finally {
            this.hideLoading();
        }
    }

    async register(event) {
        event.preventDefault();
        this.showLoading();

        const userData = {
            username: document.getElementById('regUsername').value,
            email: document.getElementById('regEmail').value,
            password: document.getElementById('regPassword').value,
            firstName: document.getElementById('regFirstName').value,
            lastName: document.getElementById('regLastName').value
        };

        try {
            const response = await fetch(`${this.baseUrl}/auth/signup`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(userData)
            });

            const data = await response.json();

            if (response.ok) {
                this.showToast('Registration successful! Please login.', 'success');
                showAuthTab('login');
            } else {
                this.showToast(data.message || 'Registration failed', 'error');
            }
        } catch (error) {
            this.showToast('Network error. Please try again.', 'error');
        } finally {
            this.hideLoading();
        }
    }

    logout() {
        this.token = null;
        this.currentUser = null;
        localStorage.removeItem('jwt_token');
        this.showAuthSection();
        this.showToast('Logged out successfully', 'success');
    }

    // Navigation Methods
    showSection(sectionName) {
        // Hide all sections
        document.querySelectorAll('.section').forEach(section => {
            section.style.display = 'none';
        });

        // Show selected section
        document.getElementById(sectionName).style.display = 'block';

        // Update active nav link
        document.querySelectorAll('.nav-link').forEach(link => {
            link.classList.remove('active');
        });

        // Load section data
        switch (sectionName) {
            case 'dashboard':
                this.loadDashboard();
                break;
            case 'files':
                this.loadFiles();
                break;
            case 'folders':
                this.loadFolders();
                break;
            case 'search':
                this.clearSearchResults();
                break;
        }
    }

    // Dashboard Methods
    async loadDashboard() {
        try {
            const [filesResponse, foldersResponse] = await Promise.all([
                this.apiCall('/files/my-files?size=1000', 'GET'),
                this.apiCall('/folders', 'GET')
            ]);

            const filesData = await filesResponse.json();
            const foldersData = await foldersResponse.json();

            // Update stats
            document.getElementById('totalFiles').textContent = filesData.totalElements || 0;
            document.getElementById('totalFolders').textContent = foldersData.length || 0;

            // Calculate storage used
            const totalStorage = filesData.content?.reduce((sum, file) => sum + file.fileSizeBytes, 0) || 0;
            document.getElementById('storageUsed').textContent = this.formatFileSize(totalStorage);

            // Calculate total downloads
            const totalDownloads = filesData.content?.reduce((sum, file) => sum + file.downloadCount, 0) || 0;
            document.getElementById('totalDownloads').textContent = totalDownloads;

        } catch (error) {
            console.error('Error loading dashboard:', error);
        }
    }

    // File Management Methods
    async loadFiles() {
        try {
            const response = await this.apiCall('/files/my-files', 'GET');
            const data = await response.json();
            this.files = data.content || [];
            this.displayFiles();
        } catch (error) {
            this.showToast('Error loading files', 'error');
        }
    }

    displayFiles() {
        const filesGrid = document.getElementById('filesGrid');
        filesGrid.innerHTML = '';

        if (this.files.length === 0) {
            filesGrid.innerHTML = '<div class="empty-state"><i class="fas fa-file"></i><p>No files found</p></div>';
            return;
        }

        this.files.forEach(file => {
            const fileCard = this.createFileCard(file);
            filesGrid.appendChild(fileCard);
        });
    }

    createFileCard(file) {
        const card = document.createElement('div');
        card.className = 'file-card';
        card.innerHTML = `
            <div class="file-header">
                <i class="fas ${this.getFileIcon(file.fileExtension)} file-icon"></i>
                <div class="file-info">
                    <div class="file-name">${file.originalFileName}</div>
                    <div class="file-size">${this.formatFileSize(file.fileSizeBytes)}</div>
                </div>
            </div>
            <div class="file-actions">
                <button class="action-btn download-btn" onclick="fileManager.downloadFile(${file.id})">
                    <i class="fas fa-download"></i> Download
                </button>
                <button class="action-btn edit-btn" onclick="fileManager.editFile(${file.id})">
                    <i class="fas fa-edit"></i> Edit
                </button>
                <button class="action-btn delete-btn" onclick="fileManager.deleteFile(${file.id})">
                    <i class="fas fa-trash"></i> Delete
                </button>
            </div>
        `;
        return card;
    }

    async uploadFile(event) {
        event.preventDefault();
        this.showLoading();

        const fileInput = document.getElementById('fileInput');
        const folderSelect = document.getElementById('folderSelect');
        const file = fileInput.files[0];

        if (!file) {
            this.showToast('Please select a file', 'error');
            this.hideLoading();
            return;
        }

        const formData = new FormData();
        formData.append('file', file);
        if (folderSelect.value) {
            formData.append('folderId', folderSelect.value);
        }

        try {
            const response = await fetch(`${this.baseUrl}/files/upload`, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${this.token}`
                },
                body: formData
            });

            if (response.ok) {
                this.showToast('File uploaded successfully!', 'success');
                this.closeModal('uploadModal');
                this.loadFiles();
                this.loadDashboard();
            } else {
                const error = await response.json();
                this.showToast(error.message || 'Upload failed', 'error');
            }
        } catch (error) {
            this.showToast('Network error during upload', 'error');
        } finally {
            this.hideLoading();
        }
    }

    async downloadFile(fileId) {
        try {
            const response = await fetch(`${this.baseUrl}/files/download/${fileId}`, {
                headers: {
                    'Authorization': `Bearer ${this.token}`
                }
            });

            if (response.ok) {
                const blob = await response.blob();
                const url = window.URL.createObjectURL(blob);
                const a = document.createElement('a');
                a.href = url;
                a.download = `file_${fileId}`;
                document.body.appendChild(a);
                a.click();
                window.URL.revokeObjectURL(url);
                document.body.removeChild(a);
                this.showToast('File downloaded successfully!', 'success');
            } else {
                this.showToast('Download failed', 'error');
            }
        } catch (error) {
            this.showToast('Network error during download', 'error');
        }
    }

    async deleteFile(fileId) {
        if (!confirm('Are you sure you want to delete this file?')) {
            return;
        }

        try {
            const response = await this.apiCall(`/files/${fileId}`, 'DELETE');
            if (response.ok) {
                this.showToast('File deleted successfully!', 'success');
                this.loadFiles();
                this.loadDashboard();
            } else {
                this.showToast('Delete failed', 'error');
            }
        } catch (error) {
            this.showToast('Network error during delete', 'error');
        }
    }

    // Folder Management Methods
    async loadFolders() {
        try {
            const response = await this.apiCall('/folders', 'GET');
            this.folders = await response.json();
            this.displayFolders();
            this.updateFolderSelect();
        } catch (error) {
            this.showToast('Error loading folders', 'error');
        }
    }

    displayFolders() {
        const foldersGrid = document.getElementById('foldersGrid');
        foldersGrid.innerHTML = '';

        if (this.folders.length === 0) {
            foldersGrid.innerHTML = '<div class="empty-state"><i class="fas fa-folder"></i><p>No folders found</p></div>';
            return;
        }

        this.folders.forEach(folder => {
            const folderCard = this.createFolderCard(folder);
            foldersGrid.appendChild(folderCard);
        });
    }

    createFolderCard(folder) {
        const card = document.createElement('div');
        card.className = 'folder-card';
        card.innerHTML = `
            <div class="folder-header">
                <i class="fas fa-folder folder-icon"></i>
                <div class="folder-info">
                    <div class="folder-name">${folder.name}</div>
                    <div class="folder-description">${folder.description || 'No description'}</div>
                </div>
            </div>
            <div class="folder-actions">
                <button class="action-btn edit-btn" onclick="fileManager.editFolder(${folder.id})">
                    <i class="fas fa-edit"></i> Edit
                </button>
                <button class="action-btn delete-btn" onclick="fileManager.deleteFolder(${folder.id})">
                    <i class="fas fa-trash"></i> Delete
                </button>
            </div>
        `;
        return card;
    }

    async createFolder(event) {
        event.preventDefault();
        this.showLoading();

        const name = document.getElementById('folderName').value;
        const description = document.getElementById('folderDescription').value;

        try {
            const response = await fetch(`${this.baseUrl}/folders`, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${this.token}`,
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: `name=${encodeURIComponent(name)}&description=${encodeURIComponent(description)}`
            });

            if (response.ok) {
                this.showToast('Folder created successfully!', 'success');
                this.closeModal('createFolderModal');
                this.loadFolders();
                this.loadDashboard();
            } else {
                const error = await response.json();
                this.showToast(error.message || 'Folder creation failed', 'error');
            }
        } catch (error) {
            this.showToast('Network error during folder creation', 'error');
        } finally {
            this.hideLoading();
        }
    }

    async deleteFolder(folderId) {
        if (!confirm('Are you sure you want to delete this folder?')) {
            return;
        }

        try {
            const response = await this.apiCall(`/folders/${folderId}`, 'DELETE');
            if (response.ok) {
                this.showToast('Folder deleted successfully!', 'success');
                this.loadFolders();
                this.loadDashboard();
            } else {
                this.showToast('Delete failed', 'error');
            }
        } catch (error) {
            this.showToast('Network error during delete', 'error');
        }
    }

    // Search Methods
    async searchFiles() {
        const query = document.getElementById('searchInput').value.trim();
        if (!query) {
            this.clearSearchResults();
            return;
        }

        try {
            const response = await this.apiCall(`/files/search?fileName=${encodeURIComponent(query)}`, 'GET');
            const files = await response.json();
            this.displaySearchResults(files);
        } catch (error) {
            this.showToast('Search failed', 'error');
        }
    }

    displaySearchResults(files) {
        const resultsContainer = document.getElementById('searchResults');
        resultsContainer.innerHTML = '';

        if (files.length === 0) {
            resultsContainer.innerHTML = '<div class="empty-state"><i class="fas fa-search"></i><p>No files found</p></div>';
            return;
        }

        files.forEach(file => {
            const fileCard = this.createFileCard(file);
            resultsContainer.appendChild(fileCard);
        });
    }

    clearSearchResults() {
        document.getElementById('searchResults').innerHTML = '';
    }

    // Utility Methods
    async apiCall(endpoint, method, body = null) {
        const options = {
            method,
            headers: {
                'Authorization': `Bearer ${this.token}`,
                'Content-Type': 'application/json'
            }
        };

        if (body) {
            options.body = JSON.stringify(body);
        }

        return fetch(`${this.baseUrl}${endpoint}`, options);
    }

    getFileIcon(extension) {
        const iconMap = {
            '.pdf': 'fa-file-pdf',
            '.doc': 'fa-file-word',
            '.docx': 'fa-file-word',
            '.jpg': 'fa-file-image',
            '.jpeg': 'fa-file-image',
            '.png': 'fa-file-image',
            '.gif': 'fa-file-image',
            '.mp4': 'fa-file-video',
            '.avi': 'fa-file-video',
            '.mp3': 'fa-file-audio',
            '.wav': 'fa-file-audio',
            '.zip': 'fa-file-archive',
            '.rar': 'fa-file-archive',
            '.txt': 'fa-file-alt'
        };
        return iconMap[extension?.toLowerCase()] || 'fa-file';
    }

    formatFileSize(bytes) {
        if (bytes === 0) return '0 Bytes';
        const k = 1024;
        const sizes = ['Bytes', 'KB', 'MB', 'GB'];
        const i = Math.floor(Math.log(bytes) / Math.log(k));
        return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
    }

    showLoading() {
        document.getElementById('loadingSpinner').style.display = 'flex';
    }

    hideLoading() {
        document.getElementById('loadingSpinner').style.display = 'none';
    }

    showToast(message, type = 'success') {
        const toast = document.createElement('div');
        toast.className = `toast ${type}`;
        toast.textContent = message;
        
        document.getElementById('toastContainer').appendChild(toast);
        
        setTimeout(() => {
            toast.remove();
        }, 3000);
    }

    setupEventListeners() {
        // Form submissions
        document.getElementById('uploadForm').addEventListener('submit', (e) => this.uploadFile(e));
        document.getElementById('createFolderForm').addEventListener('submit', (e) => this.createFolder(e));
    }

    updateFolderSelect() {
        const select = document.getElementById('folderSelect');
        select.innerHTML = '<option value="">Root Folder</option>';
        
        this.folders.forEach(folder => {
            const option = document.createElement('option');
            option.value = folder.id;
            option.textContent = folder.name;
            select.appendChild(option);
        });
    }

    // Modal Methods
    showUploadModal() {
        this.updateFolderSelect();
        document.getElementById('uploadModal').style.display = 'block';
    }

    showCreateFolderModal() {
        document.getElementById('createFolderModal').style.display = 'block';
    }

    closeModal(modalId) {
        document.getElementById(modalId).style.display = 'none';
    }

    // Refresh Methods
    refreshFiles() {
        this.loadFiles();
    }

    refreshFolders() {
        this.loadFolders();
    }
}

// Global Functions
function showAuthTab(tab) {
    document.querySelectorAll('.auth-form').forEach(form => {
        form.style.display = 'none';
    });
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    
    document.getElementById(tab + 'Form').style.display = 'block';
    event.target.classList.add('active');
}

function showSection(sectionName) {
    fileManager.showSection(sectionName);
}

function showUploadModal() {
    fileManager.showUploadModal();
}

function showCreateFolderModal() {
    fileManager.showCreateFolderModal();
}

function closeModal(modalId) {
    fileManager.closeModal(modalId);
}

function logout() {
    fileManager.logout();
}

function refreshFiles() {
    fileManager.refreshFiles();
}

function refreshFolders() {
    fileManager.refreshFolders();
}

function searchFiles() {
    fileManager.searchFiles();
}

// Initialize the application
let fileManager;
document.addEventListener('DOMContentLoaded', () => {
    fileManager = new FileManager();
});

// Close modals when clicking outside
window.addEventListener('click', (event) => {
    if (event.target.classList.contains('modal')) {
        event.target.style.display = 'none';
    }
});
