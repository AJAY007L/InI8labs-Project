package com.ini8labs.documentportal.controller;

import com.ini8labs.documentportal.model.ApiResponse;
import com.ini8labs.documentportal.model.Document;
import com.ini8labs.documentportal.service.DocumentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@CrossOrigin(origins = "*") // Allow all origins for development
@RestController
@RequestMapping("/api")
public class DocumentController {

    private static final Logger logger = LoggerFactory.getLogger(DocumentController.class);

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
        logger.info("DocumentController initialized");
    }

    /**
     * GET /api/documents - List all uploaded documents
     */
    @GetMapping("/documents")
    public ResponseEntity<ApiDocumentsList> getAllDocuments() {
        logger.info("GET /api/documents - Fetching all documents");
        try {
            List<Document> documents = documentService.getAllDocuments();
            logger.info("Retrieved {} documents", documents.size());
            return ResponseEntity.ok(new ApiDocumentsList(documents));
        } catch (Exception e) {
            logger.error("Error fetching documents", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null); // Or return error response
        }
    }

    /**
     * POST /api/documents/upload - Upload a new PDF document
     */
    @PostMapping("/documents/upload")
    public ResponseEntity<ApiResponse> uploadDocument(@RequestParam("pdf") MultipartFile file) {
        logger.info("POST /api/documents/upload - Uploading file: {}", file.getOriginalFilename());
        try {
            Document savedDocument = documentService.uploadDocument(file);
            logger.info("File uploaded successfully: {} with ID {}", savedDocument.getFilename(), savedDocument.getId());
            return ResponseEntity.ok(new ApiResponse(true, "File uploaded successfully", savedDocument.getId()));
        } catch (IllegalArgumentException e) {
            logger.warn("Upload validation error: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            logger.error("Upload failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to upload file"));
        }
    }

    /**
     * GET /api/documents/{id}/download - Download a specific document
     */
    @GetMapping("/documents/{id}/download")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) {
        logger.info("GET /api/documents/{}/download - Downloading document", id);
        try {
            Resource resource = documentService.downloadDocument(id);
            Document document = documentService.getDocumentById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Document not found"));

            logger.info("Document downloaded: {}", document.getFilename());
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + document.getFilename() + "\"")
                    .body(resource);

        } catch (IllegalArgumentException e) {
            logger.warn("Document not found for download: ID {}", id);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error downloading document with ID {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * DELETE /api/documents/{id} - Delete a specific document
     */
    @DeleteMapping("/documents/{id}")
    public ResponseEntity<ApiResponse> deleteDocument(@PathVariable Long id) {
        logger.info("DELETE /api/documents/{} - Deleting document", id);
        try {
            documentService.deleteDocument(id);
            logger.info("Document deleted successfully: ID {}", id);
            return ResponseEntity.ok(new ApiResponse(true, "Document deleted successfully"));
        } catch (IllegalArgumentException e) {
            logger.warn("Document not found for deletion: ID {}", id);
            return ResponseEntity.notFound()
                    .build(); // Return not found instead of ApiResponse for consistency with Express version
        } catch (Exception e) {
            logger.error("Error deleting document with ID {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to delete document"));
        }
    }

    // Helper class for documents list response
    private static class ApiDocumentsList {
        private List<Document> documents;

        public ApiDocumentsList(List<Document> documents) {
            this.documents = documents;
        }

        public List<Document> getDocuments() {
            return documents;
        }

        public void setDocuments(List<Document> documents) {
            this.documents = documents;
        }
    }
}
