import React, { useState, useEffect, useCallback } from 'react';
import './App.css';

function App() {
  const [documents, setDocuments] = useState([]);
  const [selectedFile, setSelectedFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [message, setMessage] = useState('');
  const [messageType, setMessageType] = useState(''); // 'success' or 'error'

  const API_BASE_URL = 'http://localhost:8001/api';

  const fetchDocuments = useCallback(async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/documents`);
      const data = await response.json();
      setDocuments(data.documents);
    } catch (error) {
      showMessage('Failed to fetch documents', 'error');
    }
  }, []);

  // Fetch documents on component mount
  useEffect(() => {
    fetchDocuments();
  }, [fetchDocuments]);

  const showMessage = (text, type) => {
    setMessage(text);
    setMessageType(type);
    setTimeout(() => {
      setMessage('');
      setMessageType('');
    }, 5000); // Clear message after 5 seconds
  };

  const handleFileSelect = (event) => {
    const file = event.target.files[0];
    if (file) {
      // Validate file type
      if (file.type !== 'application/pdf') {
        showMessage('Only PDF files are allowed', 'error');
        return;
      }
      // Validate file size (10MB limit)
      if (file.size > 10 * 1024 * 1024) {
        showMessage('File size must be less than 10MB', 'error');
        return;
      }
      setSelectedFile(file);
    }
  };

  const handleUpload = async () => {
    if (!selectedFile) {
      showMessage('Please select a file to upload', 'error');
      return;
    }

    setUploading(true);
    const formData = new FormData();
    formData.append('pdf', selectedFile);

    try {
      const response = await fetch(`${API_BASE_URL}/documents/upload`, {
        method: 'POST',
        body: formData,
      });

      const data = await response.json();

      if (data.success) {
        showMessage('File uploaded successfully', 'success');
        setSelectedFile(null);
        // Clear file input
        document.getElementById('file-input').value = '';
        // Refresh document list
        fetchDocuments();
      } else {
        showMessage(data.message || 'Upload failed', 'error');
      }
    } catch (error) {
      showMessage('Upload failed. Please try again.', 'error');
    } finally {
      setUploading(false);
    }
  };

  const handleDownload = async (id, filename) => {
    try {
      const response = await fetch(`${API_BASE_URL}/documents/${id}/download`);
      if (!response.ok) {
        const errorData = await response.json();
        showMessage(errorData.message || 'Download failed', 'error');
        return;
      }

      // Create blob from response and trigger download
      const blob = await response.blob();
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      window.URL.revokeObjectURL(url);
      showMessage('Download started', 'success');
    } catch (error) {
      showMessage('Download failed. Please try again.', 'error');
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this document?')) {
      return;
    }

    try {
      const response = await fetch(`${API_BASE_URL}/documents/${id}`, {
        method: 'DELETE',
      });

      const data = await response.json();

      if (data.success) {
        showMessage('Document deleted successfully', 'success');
        fetchDocuments();
      } else {
        showMessage(data.message || 'Delete failed', 'error');
      }
    } catch (error) {
      showMessage('Delete failed. Please try again.', 'error');
    }
  };

  const formatFileSize = (bytes) => {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleString();
  };

  return (
    <div className="container">
      <h1>Patient Document Portal</h1>

      {message && (
        <div className={`message ${messageType}`}>
          {message}
        </div>
      )}

      {/* Upload Section */}
      <div className="upload-section">
        <h2>Upload New Document</h2>
        <div className="upload-form">
          <input
            type="file"
            id="file-input"
            accept=".pdf"
            onChange={handleFileSelect}
            disabled={uploading}
          />
          {selectedFile && (
            <div className="file-info">
              <p>Selected: {selectedFile.name} ({formatFileSize(selectedFile.size)})</p>
            </div>
          )}
          <button
            onClick={handleUpload}
            disabled={!selectedFile || uploading}
            className="upload-btn"
          >
            {uploading ? 'Uploading...' : 'Upload PDF'}
          </button>
        </div>
      </div>

      {/* Documents List */}
      <div className="documents-section">
        <h2>My Documents</h2>
        {documents.length === 0 ? (
          <p className="no-documents">No documents uploaded yet.</p>
        ) : (
          <div className="documents-list">
            {documents.map((doc) => (
              <div key={doc.id} className="document-item">
                <div className="document-info">
                  <h3>{doc.filename}</h3>
                  <div className="document-details">
                    <span>Size: {formatFileSize(doc.filesize)}</span>
                    <span>Uploaded: {formatDate(doc.created_at)}</span>
                  </div>
                </div>
                <div className="document-actions">
                  <button
                    onClick={() => handleDownload(doc.id, doc.filename)}
                    className="btn btn-download"
                  >
                    Download
                  </button>
                  <button
                    onClick={() => handleDelete(doc.id)}
                    className="btn btn-delete"
                  >
                    Delete
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

export default App;
