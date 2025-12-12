package com.ini8labs.documentportal.repository;

import com.ini8labs.documentportal.model.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    // Find documents sorted by created date (latest first)
    List<Document> findAllByOrderByCreatedAtDesc();

    // Custom method using Spring Data naming conventions
    boolean existsByFilename(String filename);
}
