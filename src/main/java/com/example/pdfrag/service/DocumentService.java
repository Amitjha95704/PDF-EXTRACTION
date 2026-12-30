//
//package com.example.pdfrag.service;
//
//import com.example.pdfrag.entity.DocumentChunk;
//import com.example.pdfrag.exception.DocumentProcessingException;
//import com.example.pdfrag.repository.DocumentChunkRepository;
//
//import tools.jackson.databind.ObjectMapper;
//
////import com.fasterxml.jackson.core.JsonProcessingException;
////import com.fasterxml.jackson.databind.ObjectMapper;
//
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.util.ArrayList;
//import java.util.List;
//
//@Service
//public class DocumentService {
//
//    private final PdfExtractionService pdfExtractionService;
//    private final ChunkingService chunkingService;
//    private final EmbeddingService embeddingService;
//    private final DocumentChunkRepository repository;
//    private final ObjectMapper objectMapper;
//
//    public DocumentService(
//            PdfExtractionService pdfExtractionService,
//            ChunkingService chunkingService,
//            EmbeddingService embeddingService,
//            DocumentChunkRepository repository,
//            ObjectMapper objectMapper
//    ) {
//        this.pdfExtractionService = pdfExtractionService;
//        this.chunkingService = chunkingService;
//        this.embeddingService = embeddingService;
//        this.repository = repository;
//        this.objectMapper = objectMapper;
//    }
//
//    @Transactional
//    public int processDocument(MultipartFile file) {
//
//        try {
//
//            // Step 1: Extract PDF text
//            String extractedText =
//                    pdfExtractionService.extractText(file);
//
//            // Step 2: Split text into chunks
//            List<String> chunks =
//                    chunkingService.splitIntoChunks(extractedText);
//
//            if (chunks.isEmpty()) {
//                throw new DocumentProcessingException(
//                        "No text chunks generated from PDF"
//                );
//            }
//
//            String documentName = file.getOriginalFilename();
//
//            List<DocumentChunk> documentChunks =
//                    new ArrayList<>();
//
//            // Step 3: Generate embeddings and prepare records
//            for (int i = 0; i < chunks.size(); i++) {
//
//                String chunkText = chunks.get(i);
//
//                float[] embedding =
//                        embeddingService.generateEmbedding(chunkText);
//
//                // Step 4: Convert embedding into JSON
//                String embeddingJson =
//                        objectMapper.writeValueAsString(embedding);
//
//                DocumentChunk documentChunk =
//                        DocumentChunk.builder()
//                                .documentName(documentName)
//                                .chunkText(chunkText)
//                                .embedding(embeddingJson)
//                                .chunkNumber(i)
//                                .build();
//
//                documentChunks.add(documentChunk);
//            }
//
//            // Step 5: Save all chunks in MySQL
//            repository.saveAll(documentChunks);
//
//            return documentChunks.size();
//
//        } catch (JsonProcessingException e) {
//
//            throw new DocumentProcessingException(
//                    "Failed to convert embedding into JSON"
//            );
//        }
//    }
//}


package com.example.pdfrag.service;

import com.example.pdfrag.entity.DocumentChunk;
import com.example.pdfrag.exception.DocumentProcessingException;
import com.example.pdfrag.repository.DocumentChunkRepository;
import tools.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentService {

    private final PdfExtractionService pdfExtractionService;
    private final ChunkingService chunkingService;
    private final EmbeddingService embeddingService;
    private final DocumentChunkRepository repository;
    private final ObjectMapper objectMapper;

    public DocumentService(
            PdfExtractionService pdfExtractionService,
            ChunkingService chunkingService,
            EmbeddingService embeddingService,
            DocumentChunkRepository repository,
            ObjectMapper objectMapper
    ) {
        this.pdfExtractionService = pdfExtractionService;
        this.chunkingService = chunkingService;
        this.embeddingService = embeddingService;
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public int processDocument(MultipartFile file) {

        String extractedText =
                pdfExtractionService.extractText(file);

        List<String> chunks =
                chunkingService.splitIntoChunks(extractedText);

        if (chunks.isEmpty()) {
            throw new DocumentProcessingException(
                    "No text chunks generated from PDF"
            );
        }

        String documentName = file.getOriginalFilename();

        List<DocumentChunk> documentChunks = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {

            String chunkText = chunks.get(i);

            float[] embedding =
                    embeddingService.generateEmbedding(chunkText);

            try {

                String embeddingJson =
                        objectMapper.writeValueAsString(embedding);

                DocumentChunk documentChunk =
                        DocumentChunk.builder()
                                .documentName(documentName)
                                .chunkText(chunkText)
                                .embedding(embeddingJson)
                                .chunkNumber(i)
                                .build();

                documentChunks.add(documentChunk);

            } catch (Exception e) {

                throw new DocumentProcessingException(
                        "Failed to convert embedding into JSON"
                );
            }
        }

        repository.saveAll(documentChunks);

        return documentChunks.size();
    }
}

