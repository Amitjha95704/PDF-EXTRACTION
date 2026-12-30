
package com.example.pdfrag.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class ChatResponse {

    private String question;

    private String answer;

    private List<String> sources;
}
