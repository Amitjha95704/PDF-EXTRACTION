
package com.example.pdfrag.repository;

import com.example.pdfrag.entity.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentChunkRepository
        extends JpaRepository<DocumentChunk, Long> {

    List<DocumentChunk> findByDocumentName(String documentName);

    void deleteByDocumentName(String documentName);
    boolean existsByDocumentName(String documentName);

}
