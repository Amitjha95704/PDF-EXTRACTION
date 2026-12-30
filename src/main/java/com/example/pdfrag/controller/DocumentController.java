
package com.example.pdfrag.controller;

import com.example.pdfrag.dto.DocumentUploadResponse;
import com.example.pdfrag.service.DocumentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/upload")
    public ResponseEntity<DocumentUploadResponse> uploadDocument(
            @RequestParam("file") MultipartFile file
    ) {

        int totalChunks =
                documentService.processDocument(file);

        DocumentUploadResponse response =
                DocumentUploadResponse.builder()
                        .message("Document uploaded and processed successfully")
                        .documentName(file.getOriginalFilename())
                        .totalChunks(totalChunks)
                        .build();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
