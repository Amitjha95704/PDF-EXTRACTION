//
//package com.example.pdfrag.service;
//
//import com.example.pdfrag.entity.DocumentChunk;
//import com.example.pdfrag.repository.DocumentChunkRepository;
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.ObjectMapper;
//
//import org.springframework.stereotype.Service;
//
//import java.util.Comparator;
//import java.util.List;
//
//@Service
//public class VectorSearchService {
//
//    private final DocumentChunkRepository repository;
//    private final EmbeddingService embeddingService;
//    private final ObjectMapper objectMapper;
//
//    public VectorSearchService(
//            DocumentChunkRepository repository,
//            EmbeddingService embeddingService,
//            ObjectMapper objectMapper
//    ) {
//        this.repository = repository;
//        this.embeddingService = embeddingService;
//        this.objectMapper = objectMapper;
//    }
//
//    public List<DocumentChunk> searchSimilarChunks(
//            String question,
//            int topK
//    ) {
//
//        // Step 1: Generate question embedding
//        float[] questionEmbedding =
//                embeddingService.generateEmbedding(question);
//
//        // Step 2: Retrieve all stored chunks
//        List<DocumentChunk> allChunks =
//                repository.findAll();
//
//        // Step 3: Calculate similarity for every chunk
//        return allChunks.stream()
//                .map(chunk -> {
//                    try {
//
//                        float[] storedEmbedding =
//                                objectMapper.readValue(
//                                        chunk.getEmbedding(),
//                                        float[].class
//                                );
//
//                        double similarity = cosineSimilarity(
//                                questionEmbedding,
//                                storedEmbedding
//                        );
//
//                        return new ScoredChunk(chunk, similarity);
//
//                    } catch (Exception e) {
//                        throw new IllegalStateException(
//                                "Failed to read stored embedding", e
//                        );
//                    }
//                })
//
//                // Step 4: Sort by highest similarity
//                .sorted(
//                        Comparator.comparingDouble(
//                                ScoredChunk::similarity
//                        ).reversed()
//                )
//
//                // Step 5: Select top K chunks
//                .limit(Math.max(0, topK))
//
//                // Step 6: Return matching document chunks
//                .map(ScoredChunk::chunk)
//                .toList();
//    }
//
//    private double cosineSimilarity(float[] vectorA, float[] vectorB) {
//
//        if (vectorA.length != vectorB.length) {
//            throw new IllegalArgumentException(
//                    "Embedding dimensions do not match"
//            );
//        }
//
//        double dotProduct = 0;
//        double magnitudeA = 0;
//        double magnitudeB = 0;
//
//        for (int i = 0; i < vectorA.length; i++) {
//
//            dotProduct += vectorA[i] * vectorB[i];
//
//            magnitudeA += vectorA[i] * vectorA[i];
//
//            magnitudeB += vectorB[i] * vectorB[i];
//        }
//
//        if (magnitudeA == 0 || magnitudeB == 0) {
//            return 0;
//        }
//
//        return dotProduct /
//                (Math.sqrt(magnitudeA) * Math.sqrt(magnitudeB));
//    }
//
//    private record ScoredChunk(
//            DocumentChunk chunk,
//            double similarity
//    ) {}
//}



package com.example.pdfrag.service;

import com.example.pdfrag.entity.DocumentChunk;
import com.example.pdfrag.repository.DocumentChunkRepository;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class VectorSearchService {

    private final DocumentChunkRepository repository;
    private final EmbeddingService embeddingService;
    private final ObjectMapper objectMapper;

    public VectorSearchService(
            DocumentChunkRepository repository,
            EmbeddingService embeddingService,
            ObjectMapper objectMapper) {

        this.repository = repository;
        this.embeddingService = embeddingService;
        this.objectMapper = objectMapper;
    }

    public List<DocumentChunk> searchSimilarChunks(
            String question, int topK) {

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException(
                    "Question cannot be empty"
            );
        }

        if (topK <= 0) {
            return List.of();
        }

        // Step 1: Generate embedding for the user's question
        float[] questionEmbedding =
                embeddingService.generateEmbedding(question);

        // Step 2: Fetch all document chunks from database
        List<DocumentChunk> allChunks =
                repository.findAll();

        // Step 3: Calculate similarity for every chunk
        return allChunks.stream()
                .map(chunk -> {
                    try {
                        float[] storedEmbedding =
                                objectMapper.readValue(
                                        chunk.getEmbedding(),
                                        float[].class
                                );

                        double similarity = cosineSimilarity(
                                questionEmbedding,
                                storedEmbedding
                        );

                        return new ScoredChunk(chunk, similarity);

                    } catch (Exception e) {
                        throw new RuntimeException(
                                "Failed to read embedding for chunk ID: "
                                        + chunk.getId(),
                                e
                        );
                    }
                })

                // Step 4: Sort by highest similarity
                .sorted(
                        Comparator.comparingDouble(
                                ScoredChunk::similarity
                        ).reversed()
                )

                // Step 5: Return only the top K chunks
                .limit(topK)

                // Step 6: Extract DocumentChunk objects
                .map(ScoredChunk::chunk)
                .toList();
    }

    // Cosine similarity calculation
    private double cosineSimilarity(
            float[] vectorA,
            float[] vectorB) {

        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException(
                    "Embedding dimensions do not match"
            );
        }

        double dotProduct = 0.0;
        double magnitudeA = 0.0;
        double magnitudeB = 0.0;

        for (int i = 0; i < vectorA.length; i++) {

            dotProduct += vectorA[i] * vectorB[i];

            magnitudeA += vectorA[i] * vectorA[i];

            magnitudeB += vectorB[i] * vectorB[i];
        }

        if (magnitudeA == 0 || magnitudeB == 0) {
            return 0.0;
        }

        return dotProduct /
                (Math.sqrt(magnitudeA) * Math.sqrt(magnitudeB));
    }

    // Holds a chunk and its similarity score
    private record ScoredChunk(
            DocumentChunk chunk,
            double similarity
    ) {
    }
}
