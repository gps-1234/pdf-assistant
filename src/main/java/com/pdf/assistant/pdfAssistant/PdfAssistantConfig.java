package com.pdf.assistant.pdfAssistant;

import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.cassandra.CassandraEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.UUID;

@Configuration
public class PdfAssistantConfig {

    @Value("${astra.token}")
    private String astraToken;

    @Value("${astra.database-id}")
    private String databaseID;

    @Value("${astra.database-region}")
    private String databaseRegion;

    @Value("${astra.keyspace}")
    private String keyspace;

    @Value("${astra.table}")
    private String table;

    @Value("${astra.dimension}")
    private int dimension;

    @Value("${gemini.api-key}")
    private String geminiApiKey;

    @Value("${astra.base-url}")
    private String astraBaseUrl;

    @Bean
    public EmbeddingModel embeddingModel() {
        return new AllMiniLmL6V2EmbeddingModel();
    }

    @Bean
    public CassandraEmbeddingStore astraDbEmbeddingStore() {
        System.out.println("Token: " + astraToken.substring(0, 15));
        System.out.println("DB ID: " + databaseID);
        System.out.println("Region: " + databaseRegion);
        System.out.println("Keyspace: " + keyspace);
        System.out.println("Table: " + table);
        return CassandraEmbeddingStore.builderAstra()
                .token(astraToken)
                .databaseId(UUID.fromString(databaseID))
                .databaseRegion(databaseRegion)
                .keyspace(keyspace)
                .table(table)
                .dimension(dimension)
                .build();
    }

    @Bean
    public EmbeddingStoreIngestor embeddingStoreIngestor(
            EmbeddingModel embeddingModel,
            CassandraEmbeddingStore astraDbEmbeddingStore
    ) {

        return EmbeddingStoreIngestor.builder()
                .documentSplitter(DocumentSplitters.recursive(300, 0))
                .embeddingModel(embeddingModel)
                .embeddingStore(astraDbEmbeddingStore)
                .build();
    }

    @Bean
    public GoogleAiGeminiChatModel googleAiGeminiChatModel() {

        return GoogleAiGeminiChatModel.builder()
                .apiKey(geminiApiKey)
                .modelName("gemini-2.5-flash")
                .build();
    }

    @Bean
    public PdfAssistant pdfAssistant(
            GoogleAiGeminiChatModel chatModel,
            CassandraEmbeddingStore astraDbEmbeddingStore,
            EmbeddingModel embeddingModel
    ) {

        return AiServices.builder(PdfAssistant.class)
                .chatLanguageModel(chatModel)
                .contentRetriever(
                        EmbeddingStoreContentRetriever.builder()
                                .embeddingStore(astraDbEmbeddingStore)
                                .embeddingModel(embeddingModel)
                                .maxResults(3)
                                .build()
                )
                .build();
    }

    @Bean
    public WebClient webClient() {

        return WebClient.builder()
                .baseUrl(astraBaseUrl)
                .build();
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {

        return new WebMvcConfigurer() {

            @Override
            public void addCorsMappings(CorsRegistry registry) {

                registry.addMapping("/**")
                        .allowedOrigins("http://localhost:63342")
                        .allowedMethods("GET", "POST", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}