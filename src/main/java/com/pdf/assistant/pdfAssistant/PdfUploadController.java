package com.pdf.assistant.pdfAssistant;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor  // ✅ Replaces manual constructor
@Slf4j                    // ✅ Replaces System.out.println
public class PdfUploadController {

    private final EmbeddingStoreIngestor embeddingStoreIngestor;
    private final PdfProcessingService pdfProcessingService;

    @PostMapping(value = "/upload-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)  // ✅ Explicit consumes type
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) {  // ✅ Added @RequestParam

        if (file.isEmpty() || file.getContentType() == null
                || !file.getContentType().equalsIgnoreCase("application/pdf")) {
            return ResponseEntity.badRequest().body("Please upload a valid PDF file.");
        }

        try {
            //pdfProcessingService.clearPreviousPdfData();  // clears old embeddings
            //log.info("Previous PDF data cleared successfully.");

            Document document = new ApachePdfBoxDocumentParser().parse(file.getInputStream());
            embeddingStoreIngestor.ingest(document);

            String message = String.format(
                    "Successfully processed and ingested PDF: %s (Size: %d bytes)",
                    file.getOriginalFilename(), file.getSize()
            );
            log.info(message);
            return ResponseEntity.ok(message);

        } catch (Exception e) {
            log.error("Error during PDF ingestion: {}", e.getMessage(), e);  // ✅ logs full stack trace
            return ResponseEntity.internalServerError()
                    .body("Error during RAG ingestion: " + e.getMessage());
        }
    }
}