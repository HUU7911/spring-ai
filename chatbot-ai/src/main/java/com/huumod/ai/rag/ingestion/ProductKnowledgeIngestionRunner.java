package com.huumod.ai.rag.ingestion;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.function.Function;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductKnowledgeIngestionRunner implements ApplicationRunner {

    private final ObjectMapper objectMapper;
    private final VectorStore vectorStore;

    private final IngestionStateRepository stateRepository;

    private final ProductDocumentConverter productConverter;
    private final FaqPolicyDocumentConverter faqConverter;
    private final ScenarioDocumentConverter scenarioConverter;
    private final ComparisonDocumentConverter comparisonConverter;

    @Value("${app.rag.ingestion.enabled:true}")
    private boolean enabled;

    @Value("${app.rag.ingestion.skip-if-unchanged:true}")
    private boolean skipIfUnchanged;

    @Value("${app.rag.ingestion.sources.products}")
    private Resource productsResource;

    @Value("${app.rag.ingestion.sources.faq}")
    private Resource faqResource;

    @Value("${app.rag.ingestion.sources.scenarios}")
    private Resource scenariosResource;

    @Value("${app.rag.ingestion.sources.comparisons}")
    private Resource comparisonsResource;

    @Override
    public void run(ApplicationArguments args) throws Exception {

        if (!enabled) {
            log.info("RAG ingestion is disabled");
            return;
        }

        log.info("Starting Product Knowledge Ingestion");

        sync("iphone_models", productsResource, productConverter::convert);

        sync("faq_policies", faqResource, faqConverter::convert);

        sync("buying_scenarios", scenariosResource, scenarioConverter::convert);

        sync("model_comparisons", comparisonsResource, comparisonConverter::convert);

        log.info("Product Knowledge Ingestion completed");
    }

    private void sync(String sourceKey, Resource resource, Function<JsonNode, List<Document>> converter)
            throws Exception {

        byte[] bytes;

        try (var input = resource.getInputStream()) {
            bytes = input.readAllBytes();
        }

        String hash = sha256(bytes);

        var previous = stateRepository.find(sourceKey);

        if (skipIfUnchanged
                && previous.isPresent()
                && previous.get().contentHash().equals(hash)) {

            log.info("Skipping unchanged source: {}", sourceKey);

            return;
        }

        JsonNode root = objectMapper.readTree(new String(bytes, StandardCharsets.UTF_8));

        List<Document> documents = converter.apply(root);

        if (documents.isEmpty()) {
            log.warn("No documents found for {}", sourceKey);
            return;
        }

        // 1. Add new documents to Qdrant
        vectorStore.add(documents);

        // 2. Remove old documents after new indexing succeeds
        if (previous.isPresent()) {

            List<String> oldIds = previous.get().documentIds();

            if (!oldIds.isEmpty()) {
                vectorStore.delete(oldIds);
            }
        }

        // 3. Save the new ingestion manifest
        List<String> newIds = documents.stream()
                .map(Document::getId)
                .toList();

        stateRepository.save(sourceKey, hash, newIds);

        log.info("Indexed source {} with {} documents", sourceKey, documents.size());
    }

    private String sha256(byte[] bytes) throws Exception {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        return HexFormat.of().formatHex(digest.digest(bytes));
    }
}