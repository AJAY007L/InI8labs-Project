package com.ini8labs.documentportal.service;

import com.ini8labs.documentportal.model.Document;
import com.ini8labs.documentportal.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final Path uploadsPath;

    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
        this.uploadsPath = Paths.get("../uploads");
        createUploadsDirectory();
    }

    private void createUploadsDirectory() {
        try {
            if (!Files.exists(uploadsPath)) {
                Files.createDirectories(uploadsPath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not create uploads directory", e);
        }
    }

    public List<Document> getAllDocuments() {
        return documentRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Document> getDocumentById(Long id) {
        return documentRepository.findById(id);
    }

    public Document uploadDocument(MultipartFile file) {
        // Validate file
        if (file.isEmpty()) {
            throw new IllegalArgumentException("No file uploaded");
        }

        // Check file type
        if (!"application/pdf".equals(file.getContentType())) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }

        // Check file size (10MB limit)
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException("File size must be less than 10MB");
        }

        try {
            // Generate unique filename with timestamp
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename);
            String timestamp = String.valueOf(System.currentTimeMillis());
            String newFilename = timestamp + "_" + originalFilename;

            // Save file to uploads directory
            Path filePath = uploadsPath.resolve(newFilename);
            Files.write(filePath, file.getBytes());

            // Create Document entity
            Document document = new Document();
            document.setFilename(originalFilename);
            document.setFilepath(newFilename);
            document.setFilesize(file.getSize());
            document.setCreatedAt(LocalDateTime.now());

            return documentRepository.save(document);

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    public Resource downloadDocument(Long id) {
        Optional<Document> documentOpt = documentRepository.findById(id);
        if (documentOpt.isEmpty()) {
            throw new IllegalArgumentException("Document not found");
        }

        Document document = documentOpt.get();
        Path filePath = uploadsPath.resolve(document.getFilepath());

        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException("File not found on disk");
        }

        return new FileSystemResource(filePath.toFile());
    }

    public void deleteDocument(Long id) {
        Optional<Document> documentOpt = documentRepository.findById(id);
        if (documentOpt.isEmpty()) {
            throw new IllegalArgumentException("Document not found");
        }

        Document document = documentOpt.get();

        // Delete from repository first
        documentRepository.delete(document);

        // Then delete from filesystem
        try {
            Path filePath = uploadsPath.resolve(document.getFilepath());
            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }
        } catch (IOException e) {
            // Log error but don't throw - database operation succeeded
            System.err.println("Failed to delete file from disk: " + e.getMessage());
        }
    }

    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        return (lastDotIndex == -1) ? "" : filename.substring(lastDotIndex);
    }
}
