# Full Stack Developer Assessment - Design Document

## 1. Tech Stack Choices

### Q1. Frontend Framework
I chose React.js for the frontend. React is a popular, component-based library that allows for building dynamic user interfaces efficiently. It provides a virtual DOM for optimal performance and has a large ecosystem of libraries and community support. Since this is a simple application focused on file operations, React's declarative style and hooks make it ideal for managing state (like file lists and upload status) without unnecessary complexity. Alternatives like Vue.js or plain JavaScript could work, but React offers better scalability and debugging tools.

### Q2. Backend Framework
I chose Spring Boot for the backend. Spring Boot is a powerful Java framework that provides production-ready features out of the box with minimal configuration. It includes built-in support for REST APIs, JPA/database integration, file handling, and security. Unlike the original Express.js implementation, Spring Boot offers enterprise-grade reliability, strong typing, and extensive ecosystem. The Jakarta EE standards ensure long-term support and maintainability. While Express.js is lightweight, Spring Boot provides more comprehensive tooling for larger applications.

### Q3. Database
I chose SQLite for the database. SQLite is a lightweight, file-based database that requires no server setup, making it perfect for local development. It supports ACID transactions and SQL queries while keeping the application self-contained. For this simple metadata storage (filename, size, dates), SQLite's simplicity outweighs the need for PostgreSQL's scalability in this scenario. Spring Boot's JPA support makes it easy to switch to PostgreSQL or other databases if needed.

### Q4. Scalability Considerations for 1,000 Users
For 1,000 users, I would consider:
- Migrate from SQLite to PostgreSQL for better concurrency and ACID compliance
- Add user authentication and authorization (JWT tokens)
- Implement file storage in cloud service (AWS S3, Google Cloud Storage) instead of local filesystem
- Add rate limiting and input validation to prevent abuse
- Implement caching (Redis) for metadata queries
- Add background job processing for file operations
- Scale backend horizontally with load balancer and multiple instances
- Add monitoring/logging with tools like PM2 or Docker containers

## 2. Architecture Overview

```
┌─────────────────┐    HTTP/REST APIs     ┌─────────────────┐
│                 │ ────────────────────► │                 │
│   React         │                       │   Express.js    │
│   Frontend      │ ◄───────────────────── │   Backend       │
│   (Client)      │    JSON Responses      │   (Server)      │
│                 │                         │                 │
└─────────────────┘                         └─────────────────┘
        │                                             │
        │      Fetch API calls                        │
        │                                             │
        ▼                                             ▼
┌─────────────────┐                         ┌─────────────────┐
│                 │                         │                 │
│   Browser        │                         │   SQLite        │
│   DOM            │                         │   Database      │
│                 │                         │   (Metadata)    │
└─────────────────┘                         └─────────────────┘
                                                    │
                                                    ▼
                                          ┌─────────────────┐
                                          │                 │
                                          │   Local         │
                                          │   Filesystem    │
                                          │   uploads/      │
                                          │   folder        │
                                          └─────────────────┘
```

**Data Flow:**
1. User interacts with React UI in browser
2. Frontend makes HTTP requests to Express backend
3. Backend processes requests, accesses SQLite for metadata
4. File operations (upload/download) interact with local filesystem
5. Backend returns JSON responses to frontend
6. Frontend updates UI based on responses

## 3. API Specification

All endpoints are prefixed with `/api` in implementation.

### POST /api/documents/upload
**Description:** Uploads a PDF file and saves it to local storage with metadata.

**Request:**
- Method: POST
- Content-Type: multipart/form-data
- Body: Form data with file field "pdf"

**Response (Success):**
```json
{
  "success": true,
  "id": 1,
  "message": "File uploaded successfully"
}
```

**Response (Error):**
```json
{
  "success": false,
  "message": "Upload failed: Invalid file type"
}
```

### GET /api/documents
**Description:** Retrieves list of all uploaded documents with metadata.

**Request:**
- Method: GET

**Response (Success):**
```json
{
  "documents": [
    {
      "id": 1,
      "filename": "prescription.pdf",
      "filepath": "/uploads/prescription.pdf",
      "filesize": 283492,
      "created_at": "2025-01-12T10:30:00.000Z"
    }
  ]
}
```

### GET /api/documents/:id/download
**Description:** Downloads the specified document file.

**Request:**
- Method: GET
- URL Parameter: id (document ID)

**Response (Success):**
- Content-Type: application/pdf
- Content-Disposition: attachment; filename="prescription.pdf"
- Binary PDF content

**Response (Error):**
```json
{
  "success": false,
  "message": "Document not found"
}
```

### DELETE /api/documents/:id
**Description:** Deletes the specified document and removes from storage.

**Request:**
- Method: DELETE
- URL Parameter: id (document ID)

**Response (Success):**
```json
{
  "success": true,
  "message": "Document deleted successfully"
}
```

**Response (Error):**
```json
{
  "success": false,
  "message": "Document not found"
}
```

## 4. Data Flow Description

### Q5. File Upload Process:
1. User selects PDF file in React frontend
2. Frontend validates file type/size client-side
3. Frontend sends multipart/form-data POST request to `/api/documents/upload`
4. Express server receives request, uses multer middleware to handle file upload
5. Server validates file is PDF and within size limits
6. File is written to local `uploads/` directory with timestamped filename
7. Metadata is inserted into SQLite table (`id`, `filename`, `filepath`, `filesize`, `created_at`)
8. Server returns success response with document ID
9. Frontend shows success message and refreshes document list

### File Download Process:
1. User clicks download button for specific file in React UI
2. Frontend makes GET request to `/api/documents/:id/download`
3. Backend queries SQLite for document metadata by ID
4. If found, sets appropriate headers (Content-Disposition: attachment)
5. Streams file content from local `uploads/` directory to response
6. Browser triggers download with correct filename

## 5. Assumptions

### Q6. Assumptions Made:
- Single user system (no authentication needed as specified)
- PDF files only (validation enforced, common in medical documents)
- Files stored locally (suitable for local development, cloud storage for production)
- Reasonable file size limits (10MB max to prevent abuse)
- Simple database schema (additional fields could be added for audit trails)
- No concurrent access issues (SQLite works for light traffic)
- Local development environment (CORS not a concern)
- No file versioning (each upload is a new document)
- Basic error handling (comprehensive error handling better in production)
- No CDN or optimization for static files (focus on functionality)
