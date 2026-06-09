package com.pdf.assistant.pdfAssistant;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@Slf4j
public class PdfProcessingService {

    private final WebClient webClient;

    @Value("${astra.token}")
    private String astraToken;

    @Value("${astra.keyspace}")
    private String keyspace;

    @Value("${astra.table}")
    private String tableName;

    public PdfProcessingService(WebClient webClient) {
        this.webClient = webClient;
    }

    public void clearPreviousPdfData() {

        try {

            webClient.delete()
                    .uri("/api/rest/v2/keyspaces/{keyspace}/{table}",
                            keyspace,
                            tableName)
                    .header(HttpHeaders.CONTENT_TYPE,
                            MediaType.APPLICATION_JSON_VALUE)
                    .header("X-Cassandra-Token", astraToken)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("Cleared table {}.{}", keyspace, tableName);

        } catch (Exception e) {

            log.error("Failed to clear Astra table", e);

            throw new RuntimeException(
                    "Failed to clear previous PDF data",
                    e
            );
        }
    }
}