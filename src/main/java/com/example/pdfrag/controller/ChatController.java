
package com.example.pdfrag.controller;

import com.example.pdfrag.dto.ChatRequest;
import com.example.pdfrag.dto.ChatResponse;
import com.example.pdfrag.service.RagService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final RagService ragService;

    public ChatController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/ask")
    public ResponseEntity<ChatResponse> askQuestion(
            @Valid @RequestBody ChatRequest request
    ) {

        ChatResponse response =
                ragService.askQuestion(request.getQuestion());

        return ResponseEntity.ok(response);
    }
}
