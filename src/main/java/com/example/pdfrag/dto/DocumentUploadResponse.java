
package com.example.pdfrag.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class DocumentUploadResponse {

    private String message;

    private String documentName;

    private int totalChunks;
}
