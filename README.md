# Patient Document Portal

A simple full-stack web application that allows users to upload, view, download, and manage their medical documents (PDF files).

## Features

- Upload PDF documents to a secure storage
- View all uploaded documents with metadata (filename, size, upload date)
- Download documents directly from the browser
- Delete documents when no longer needed
- Client-side validation for file type and size
- Clean, responsive UI with success/error messaging

## Tech Stack

This project includes two backend implementations for comparison:

### Frontend
- React.js v18
- CSS3 for styling
- Axios for API calls
- Responsive design for mobile and desktop

### Backend Options

#### Option 1: Node.js/Express (Original)
- Node.js with Express.js
- SQLite3 database for metadata storage
- Multer for file upload handling
- CORS enabled for cross-origin requests

#### Option 2: Spring Boot/Java (Enhanced)
- Spring Boot 3.2.1 with Jakarta EE
- Spring Data JPA with Hibernate
- SQLite for lightweight database
- Spring Web MVC for REST APIs
- Built-in file upload support

### Database
- SQLite with a `documents` table:
  - `id`: Primary key (auto-increment)
  - `filename`: Original filename
  - `filepath`: Server-side filename
  - `filesize`: File size in bytes
  - `created_at`: Upload timestamp

## Prerequisites

### Backend Options (Choose One):
- **Node.js Backend**: Node.js v16+ and npm
- **Spring Boot Backend**: JDK 17+ and Maven

### Frontend:
- Node.js (v16 or higher)
- npm (comes with Node.js)

## Local Setup Instructions

### Prerequisites
- Node.js (v16 or higher)
- npm (comes with Node.js)

### Installation

1. **Clone the repository** (if applicable)
   ```bash
   git clone <your-repo-url>
   cd INI8LABS
   ```

2. **Install frontend dependencies**
   ```bash
   cd frontend
   npm install
   cd ..
   ```

### Running the Application

Choose one backend option, then start the frontend.

#### Option 2: Spring Boot Backend

1. **Start the backend server**
   ```bash
   cd spring-backend
   mvn spring-boot:run
   ```
   The backend will run on http://localhost:8001

2. **Start the frontend development server** (in a new terminal)
   ```bash
   cd frontend
   npm start
   ```
   The frontend will run on http://localhost:3000

3. **Open the application**
   Open your browser and navigate to http://localhost:3000

   **Note:** Update the frontend API base URL to match the chosen backend:
   - For Node.js backend: http://localhost:5000/api
   - For Spring Boot backend: http://localhost:8001/api

## API Endpoints

All API endpoints are prefixed with `/api`.

**Base URLs:**
- Spring Boot Backend: `http://localhost:8001/api`

### GET /api/documents
Retrieves a list of all uploaded documents.

**Response:**
```json
{
  "documents": [
    {
      "id": 1,
      "filename": "prescription.pdf",
      "filepath": "1702398723456_prescription.pdf",
      "filesize": 283492,
      "created_at": "2025-01-12T17:30:00.000Z"
    }
  ]
}
```

### POST /api/documents/upload
Uploads a new PDF document.

**Request:**
- Content-Type: `multipart/form-data`
- Body: Form data with field `pdf` (file)

**Response (Success):**
```json
{
  "success": true,
  "id": 1,
  "message": "File uploaded successfully"
}
```

### GET /api/documents/:id/download
Downloads a specific document by ID.

**Response:** Binary PDF file with appropriate headers for download.

### DELETE /api/documents/:id
Deletes a document by ID from both database and filesystem.

**Response (Success):**
```json
{
  "success": true,
  "message": "Document deleted successfully"
}
```

## API Usage Examples

### Using Curl

**Upload a PDF to Node.js Backend:**
```bash
curl -X POST -F "pdf=@/path/to/your/document.pdf" http://localhost:5000/api/documents/upload
```

**Upload a PDF to Spring Boot Backend:**
```bash
curl -X POST -F "pdf=@/path/to/your/document.pdf" http://localhost:8001/api/documents/upload
```

**List documents (Node.js):**
```bash
curl http://localhost:5000/api/documents
```

**List documents (Spring Boot):**
```bash
curl http://localhost:8001/api/documents
```

**Download a document (Node.js):**
```bash
curl -O -J http://localhost:5000/api/documents/1/download
```

**Download a document (Spring Boot):**
```bash
curl -O -J http://localhost:8001/api/documents/1/download
```

**Delete a document (Node.js):**
```bash
curl -X DELETE http://localhost:5000/api/documents/1
```

**Delete a document (Spring Boot):**
```bash
curl -X DELETE http://localhost:8001/api/documents/1
```

### Using JavaScript (fetch)

```javascript
const API_BASE_URL = 'http://localhost:8001/api'; // For Spring Boot Backend

// Upload file
const formData = new FormData();
formData.append('pdf', fileInput.files[0]);

fetch(`${API_BASE_URL}/documents/upload`, {
  method: 'POST',
  body: formData
})
.then(response => response.json())
.then(data => console.log(data));

// List documents
fetch(`${API_BASE_URL}/documents`)
.then(response => response.json())
.then(data => console.log(data));
```

## File Storage

- Uploaded files are stored in the `uploads/` directory
- Files are renamed with a timestamp prefix to prevent conflicts
- File metadata is stored in SQLite database (`documents.db`)
- Maximum file size is limited to 10MB
- Only PDF files are accepted

## Testing the Application

1. After starting both servers, open http://localhost:3000 in your browser
2. You should see the "Patient Document Portal" interface
3. Try uploading a PDF file (select a small PDF file to test)
4. The document should appear in the list below
5. Test downloading by clicking the "Download" button
6. Test deleting by clicking the "Delete" button (you'll be asked to confirm)

## Troubleshooting

### Backend Issues
- Ensure port 5000 is not in use by other applications
- Check that the `uploads/` directory exists
- Check the backend console for error messages

### Frontend Issues
- Ensure port 3000 is not in use
- The backend must be running for API calls to work
- Check the browser console for JavaScript errors
- Clear browser cache if experiencing caching issues

### Database Issues
- If the database file `documents.db` gets corrupted, delete it and restart the server (it will recreate the table)

## Design Decisions

This application was designed with simplicity and security in mind:

- **Single-user system**: No authentication needed for this assessment
- **Local storage**: Files stored on the local filesystem for easy development
- **SQLite database**: Lightweight and perfect for small-scale applications
- **PDF-only restriction**: Medical documents are commonly PDFs
- **File size limits**: Prevents abuse and conserves storage
- **Timestamped filenames**: Prevents conflicts when uploading files with same names

## Future Enhancements

For production use, consider:
- User authentication and authorization
- Cloud storage (AWS S3, Google Cloud Storage)
- File encryption at rest
- Scalable database (PostgreSQL)
- Audit logging
- File versioning
- Large file chunked uploads
- Background processing for file operations

## License

This project is for educational purposes as part of a developer assessment.
