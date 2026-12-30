
package com.example.pdfrag.service;

import com.example.pdfrag.dto.ChatResponse;
import com.example.pdfrag.entity.DocumentChunk;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagService {

    private final VectorSearchService vectorSearchService;
    private final ChatClient chatClient;

    public RagService(
            VectorSearchService vectorSearchService,
            ChatClient.Builder chatClientBuilder
    ) {
        this.vectorSearchService = vectorSearchService;
        this.chatClient = chatClientBuilder.build();
    }

    public ChatResponse askQuestion(String question) {

        // Step 1: Retrieve relevant chunks
        List<DocumentChunk> relevantChunks =
                vectorSearchService.searchSimilarChunks(
                        question,
                        3
                );

        if (relevantChunks.isEmpty()) {
            return ChatResponse.builder()
                    .question(question)
                    .answer("No relevant information found in uploaded documents.")
                    .sources(List.of())
                    .build();
        }

        // Step 2: Prepare context from retrieved chunks
        StringBuilder context = new StringBuilder();

        for (DocumentChunk chunk : relevantChunks) {

            context.append(chunk.getChunkText())
                    .append("\n\n");
        }

        // Step 3: Construct prompt
        String prompt = """
                You are a helpful document question-answering assistant.

                Answer the user's question using ONLY the provided context.

                If the answer is not available in the context,
                clearly say that the information is not available
                in the uploaded document.

                Do not make up information.

                CONTEXT:
                %s

                QUESTION:
                %s

                ANSWER:
                """.formatted(context, question);

        // Step 4: Generate answer using Ollama
        String answer = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        // Step 5: Collect source document names
        List<String> sources = relevantChunks.stream()
                .map(DocumentChunk::getDocumentName)
                .distinct()
                .toList();

        // Step 6: Return response
        return ChatResponse.builder()
                .question(question)
                .answer(answer)
                .sources(sources)
                .build();
    }
}
