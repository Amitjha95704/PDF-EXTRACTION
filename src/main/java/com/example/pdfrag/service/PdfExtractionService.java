
package com.example.pdfrag.service;

//import com.example.pdfrag.exception.DocumentProcessingException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.pdfrag.exception.DocumentProcessingException;

import java.io.IOException;



@Service
public class PdfExtractionService {

    public String extractText(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new DocumentProcessingException(
                    "PDF file cannot be empty"
            );
        }

        if (!file.getOriginalFilename()
                .toLowerCase()
                .endsWith(".pdf")) {

            throw new DocumentProcessingException(
                    "Only PDF files are allowed"
            );
        }

        try (PDDocument document =
                     Loader.loadPDF(file.getBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();

            String extractedText = stripper.getText(document);

            if (extractedText == null || extractedText.isBlank()) {
                throw new DocumentProcessingException(
                        "No readable text found in PDF"
                );
            }

            return extractedText;

        } catch (IOException e) {

            throw new DocumentProcessingException(
                    "Failed to extract text from PDF: " + e.getMessage()
            );
        }
    }
}
